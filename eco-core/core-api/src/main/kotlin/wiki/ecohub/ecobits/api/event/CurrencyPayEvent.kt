package wiki.ecohub.ecobits.api.event

import wiki.ecohub.ecobits.api.currency.Currency
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.math.BigDecimal

/**
 * Fired when [player] pays [recipient], after the command checks and before any balance changes.
 * Cancelling it leaves both balances untouched and sends no message.
 * Asynchronous when fired off a server thread, as Bukkit requires.
 *
 * @property player The player paying.
 * @property recipient The player being paid.
 * @property currency The currency being paid.
 * @property amount The amount being paid.
 * @param isAsync Whether the event is fired off a server thread.
 */
class CurrencyPayEvent(
    override val player: Player,
    val recipient: OfflinePlayer,
    override val currency: Currency,
    val amount: BigDecimal,
    isAsync: Boolean
) : Event(isAsync), Cancellable, CurrencyEvent {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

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
