package com.willfp.ecobits.currencies.service

import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.runOwnedIfOnline
import java.math.BigDecimal

/** Told after a balance goes up. */
fun interface BalanceGains {
    fun gained(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal)
}

/** Fires [CurrencyGainEvent] on the player's region, as listeners act on the player. */
class CurrencyGainEvents(private val plugin: EcoPlugin) : BalanceGains {
    override fun gained(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal) {
        player.runOwnedIfOnline(plugin) {
            Bukkit.getPluginManager().callEvent(CurrencyGainEvent(player, currency, amount, newBalance))
        }
    }
}
