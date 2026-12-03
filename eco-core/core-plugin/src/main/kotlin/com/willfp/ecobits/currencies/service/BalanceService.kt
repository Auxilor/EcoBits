package com.willfp.ecobits.currencies.service

import com.willfp.ecobits.currencies.model.PaymentResult
import org.bukkit.OfflinePlayer
import java.math.BigDecimal
import java.util.Objects

private const val BALANCE_LOCK_STRIPES = 64

/** Every balance change, each made in one atomic step so concurrent changes cannot overwrite each other. */
class BalanceService(
    private val store: BalanceStore,
    private val gains: BalanceGains
) {
    private val locks = Array(BALANCE_LOCK_STRIPES) { Any() }

    fun getBalance(player: OfflinePlayer, currency: Currency): BigDecimal = store.read(player, currency)

    fun setBalance(player: OfflinePlayer, currency: Currency, balance: BigDecimal) {
        changeBalance(player, currency) { balance }
    }

    fun adjustBalance(player: OfflinePlayer, currency: Currency, by: BigDecimal) {
        changeBalance(player, currency) { it + by }
    }

    /**
     * Replaces the balance with [change] of the current balance, clamped to the currency's limits.
     * When [change] returns null the balance is left as it is.
     *
     * @return If the balance was changed.
     */
    fun changeBalance(player: OfflinePlayer, currency: Currency, change: (BigDecimal) -> BigDecimal?): Boolean {
        val (previous, current) = synchronized(lockFor(player, currency)) {
            val balance = store.read(player, currency)
            val coerced = currency.limits.coerce(change(balance) ?: return false)

            store.write(player, currency, coerced)

            balance to coerced
        }

        if (current > previous) {
            gains.gained(player, currency, amount = current - previous, newBalance = current)
        }

        return true
    }

    /** Moves [amount] from [sender] to [recipient], holding both balances so nothing lands in between. */
    fun pay(sender: OfflinePlayer, recipient: OfflinePlayer, currency: Currency, amount: BigDecimal): PaymentResult {
        val (first, second) = listOf(lockIndex(sender, currency), lockIndex(recipient, currency)).sorted()
        var recipientBalance = BigDecimal.ZERO

        val result = synchronized(locks[first]) {
            synchronized(locks[second]) {
                val senderBalance = store.read(sender, currency)
                recipientBalance = store.read(recipient, currency) + amount

                currency.limits.payment(senderBalance, recipientBalance, amount).also { payment ->
                    if (payment == PaymentResult.PAID) {
                        store.write(sender, currency, senderBalance - amount)
                        store.write(recipient, currency, recipientBalance)
                    }
                }
            }
        }

        if (result == PaymentResult.PAID) {
            gains.gained(recipient, currency, amount = amount, newBalance = recipientBalance)
        }

        return result
    }

    private fun lockFor(player: OfflinePlayer, currency: Currency): Any = locks[lockIndex(player, currency)]

    private fun lockIndex(player: OfflinePlayer, currency: Currency): Int =
        Math.floorMod(Objects.hash(player.uniqueId, currency.id), locks.size)
}
