package wiki.ecohub.ecobits.currencies.service

import org.bukkit.OfflinePlayer
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned

/** Runs an action for every saved player, in the background. */
fun interface SavedPlayers {
    fun forEach(failureMessage: String, then: () -> Unit, action: (OfflinePlayer) -> Unit)
}

/** Every player eco has saved data for, each on their own region. */
class EcoSavedPlayers(private val plugin: EcoPlugin) : SavedPlayers {
    override fun forEach(failureMessage: String, then: () -> Unit, action: (OfflinePlayer) -> Unit) {
        forEachSavedPlayerOwned(plugin, failureMessage, then = then) { action(it) }
    }
}
