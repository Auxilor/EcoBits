package wiki.ecohub.ecobits.currencies.service

import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.api.balance.PaymentResult
import wiki.ecohub.ecobits.api.currency.Currency as CurrencyApi
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.math.BigDecimal
import java.util.Objects

private const val BALANCE_LOCK_STRIPES = 64

/**
 * Every balance change, each made in one atomic step so concurrent changes cannot overwrite each other.
 * A change is clamped to the currency's limits; one whose result is null leaves the balance as it is.
 */
class BalanceService(
    private val store: BalanceStore,
    private val events: BalanceEvents,
    private val savedPlayers: SavedPlayers,
    private val resolve: (CurrencyApi) -> Currency
) : BalancesManager {
    private val locks = Array(BALANCE_LOCK_STRIPES) { Any() }

    override fun getBalance(player: OfflinePlayer, currency: CurrencyApi): BigDecimal =
        store.read(player, resolve(currency))

    override fun setBalance(player: OfflinePlayer, currency: CurrencyApi, amount: BigDecimal) {
        changeBalance(player, resolve(currency)) { amount }
    }

    override fun giveBalance(player: OfflinePlayer, currency: CurrencyApi, amount: BigDecimal) {
        changeBalance(player, resolve(currency)) { it + amount }
    }

    override fun takeBalance(player: OfflinePlayer, currency: CurrencyApi, amount: BigDecimal) {
        changeBalance(player, resolve(currency)) { it - amount }
    }

    override fun resetBalance(player: OfflinePlayer, currency: CurrencyApi) {
        setBalance(player, currency, currency.limits.defaultBalance)
    }

    override fun resetAllBalances(currency: CurrencyApi, onComplete: Runnable) {
        savedPlayers.forEach("Failed to reset ${currency.id} for every player", { onComplete.run() }) {
            resetBalance(it, currency)
        }
    }

    override fun deposit(player: OfflinePlayer, currency: CurrencyApi, amount: BigDecimal): Boolean {
        val resolved = resolve(currency)
        return changeBalance(player, resolved) { balance -> (balance + amount).takeIf { resolved.rules.fits(it) } }
    }

    override fun withdraw(player: OfflinePlayer, currency: CurrencyApi, amount: BigDecimal): Boolean =
        changeBalance(player, resolve(currency)) { balance -> if (balance < amount) null else balance - amount }

    override fun pay(
        payer: Player,
        recipient: OfflinePlayer,
        currency: CurrencyApi,
        amount: BigDecimal
    ): PaymentResult {
        val resolved = resolve(currency)

        if (!events.paying(payer, recipient, resolved, amount)) {
            return PaymentResult.CANCELLED
        }

        val (first, second) = listOf(lockIndex(payer, resolved), lockIndex(recipient, resolved)).sorted()
        var payerBalance = BigDecimal.ZERO
        var recipientBalance = BigDecimal.ZERO

        val result = synchronized(locks[first]) {
            synchronized(locks[second]) {
                val balance = store.read(payer, resolved)
                payerBalance = balance - amount
                recipientBalance = store.read(recipient, resolved) + amount

                resolved.rules.payment(balance, recipientBalance, amount).also { payment ->
                    if (payment == PaymentResult.PAID) {
                        store.write(payer, resolved, payerBalance)
                        store.write(recipient, resolved, recipientBalance)
                    }
                }
            }
        }

        if (result == PaymentResult.PAID) {
            events.lost(payer, resolved, amount = amount, newBalance = payerBalance)
            events.gained(recipient, resolved, amount = amount, newBalance = recipientBalance)
        }

        return result
    }

    private fun changeBalance(player: OfflinePlayer, currency: Currency, change: (BigDecimal) -> BigDecimal?): Boolean {
        val (previous, current) = synchronized(locks[lockIndex(player, currency)]) {
            val balance = store.read(player, currency)
            val coerced = currency.rules.coerce(change(balance) ?: return false)

            store.write(player, currency, coerced)

            balance to coerced
        }

        if (current > previous) {
            events.gained(player, currency, amount = current - previous, newBalance = current)
        } else if (current < previous) {
            events.lost(player, currency, amount = previous - current, newBalance = current)
        }

        return true
    }

    private fun lockIndex(player: OfflinePlayer, currency: Currency): Int =
        Math.floorMod(Objects.hash(player.uniqueId, currency.id), locks.size)
}
