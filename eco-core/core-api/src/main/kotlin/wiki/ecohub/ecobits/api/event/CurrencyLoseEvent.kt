package wiki.ecohub.ecobits.api.event

import wiki.ecohub.ecobits.api.currency.Currency
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.math.BigDecimal

/**
 * Fired after a balance goes down, on the player's region when they are online.
 * Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property player The player whose balance changed.
 * @property currency The currency of the balance.
 * @property amountLost How much the balance went down by.
 * @property newBalance The balance after the change.
 * @param isAsync Whether the event is fired off a server thread.
 */
class CurrencyLoseEvent(
    override val player: OfflinePlayer,
    override val currency: Currency,
    val amountLost: BigDecimal,
    val newBalance: BigDecimal,
    isAsync: Boolean
) : Event(isAsync), CurrencyEvent {
    override fun getHandlers(): HandlerList = HANDLERS

    /** Bukkit handler list holder. */
    companion object {
        private val HANDLERS = HandlerList()

        /**
         * Gets the handlers for this event.
         *
         * @return The handler list.
         */
        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
