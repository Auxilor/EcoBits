package wiki.ecohub.ecobits.api.balance

import wiki.ecohub.ecobits.api.currency.Currency
import wiki.ecohub.ecobits.api.event.CurrencyGainEvent
import wiki.ecohub.ecobits.api.event.CurrencyLoseEvent
import wiki.ecohub.ecobits.api.event.CurrencyPayEvent
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.math.BigDecimal

/**
 * Each player's balances. Every change is atomic and fires [CurrencyGainEvent] when the balance
 * goes up or [CurrencyLoseEvent] when it goes down.
 */
interface BalancesManager {
    /**
     * Gets a player's balance.
     *
     * @param player The player.
     * @param currency The currency.
     * @return The balance.
     */
    fun getBalance(player: OfflinePlayer, currency: Currency): BigDecimal

    /** As `/ecobits set` does, clamped between zero and the maximum. */
    fun setBalance(player: OfflinePlayer, currency: Currency, amount: BigDecimal)

    /** As `/ecobits give` and paid-out prices do, stopping at the maximum. */
    fun giveBalance(player: OfflinePlayer, currency: Currency, amount: BigDecimal)

    /** As `/ecobits take` and prices do, stopping at zero. */
    fun takeBalance(player: OfflinePlayer, currency: Currency, amount: BigDecimal)

    /** Back to the currency's default, as `/ecobits reset <player>` does. */
    fun resetBalance(player: OfflinePlayer, currency: Currency)

    /**
     * Every saved player back to the default, as `/ecobits reset all` does. Runs in the background;
     * [onComplete] runs once every player is done.
     */
    fun resetAllBalances(currency: Currency, onComplete: Runnable)

    /**
     * Adds [amount] as Vault does, refused when it would go past the maximum.
     *
     * @return If the balance changed.
     */
    fun deposit(player: OfflinePlayer, currency: Currency, amount: BigDecimal): Boolean

    /**
     * Takes [amount] as Vault does, refused when the balance is lower.
     *
     * @return If the balance changed.
     */
    fun withdraw(player: OfflinePlayer, currency: Currency, amount: BigDecimal): Boolean

    /**
     * Moves [amount] from [payer] to [recipient] in one step, as `/ecobits pay` does, after a
     * [CurrencyPayEvent]. Does not check [Currency.isPayable].
     */
    fun pay(payer: Player, recipient: OfflinePlayer, currency: Currency, amount: BigDecimal): PaymentResult
}
