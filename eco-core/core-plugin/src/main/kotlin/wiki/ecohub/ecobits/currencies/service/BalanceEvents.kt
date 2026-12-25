package wiki.ecohub.ecobits.currencies.service

import wiki.ecohub.core.platform.isTickThread
import wiki.ecohub.ecobits.api.event.CurrencyGainEvent
import wiki.ecohub.ecobits.api.event.CurrencyLoseEvent
import wiki.ecohub.ecobits.api.event.CurrencyPayEvent
import org.bukkit.Bukkit
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.event.Event
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.runOwnedIfOnline
import java.math.BigDecimal

/** Told about balance changes, so they can be announced. */
interface BalanceEvents {
    /** @return False to stop the payment. */
    fun paying(payer: Player, recipient: OfflinePlayer, currency: Currency, amount: BigDecimal): Boolean

    fun gained(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal)

    fun lost(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal)
}

/**
 * Fires the EcoBits events; gains and losses on the player's region, as listeners act on the player. Those events are
 * created there too, since that can be another thread than the one that changed the balance.
 */
class CurrencyBalanceEvents(private val plugin: EcoPlugin) : BalanceEvents {
    override fun paying(payer: Player, recipient: OfflinePlayer, currency: Currency, amount: BigDecimal): Boolean {
        val event = CurrencyPayEvent(payer, recipient, currency, amount, isAsync = isOffTickThread())
        Bukkit.getPluginManager().callEvent(event)
        return !event.isCancelled
    }

    override fun gained(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal) {
        callOwned(player) { CurrencyGainEvent(player, currency, amount, newBalance, isOffTickThread()) }
    }

    override fun lost(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal) {
        callOwned(player) { CurrencyLoseEvent(player, currency, amount, newBalance, isOffTickThread()) }
    }

    private fun callOwned(player: OfflinePlayer, createEvent: () -> Event) {
        player.runOwnedIfOnline(plugin) {
            Bukkit.getPluginManager().callEvent(createEvent())
        }
    }
}

private fun isOffTickThread(): Boolean = !Bukkit.getServer().isTickThread()
