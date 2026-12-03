package com.willfp.ecobits.api.event

import com.willfp.ecobits.api.currency.Currency
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import java.math.BigDecimal

/**
 * Fired after a balance goes up, on the player's region when they are online.
 * Asynchronous when fired off a server thread, as Bukkit requires.
 */
@Suppress("F010")
class CurrencyGainEvent(
    override val player: OfflinePlayer,
    override val currency: Currency,
    val amountGained: BigDecimal,
    val newBalance: BigDecimal
) : Event(!Bukkit.isPrimaryThread()), CurrencyEvent {
    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
