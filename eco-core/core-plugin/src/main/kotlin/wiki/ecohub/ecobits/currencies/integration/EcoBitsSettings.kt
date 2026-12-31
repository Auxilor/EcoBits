package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.text.formatEco

/** The plugin-wide settings in `config.yml` and the lang file. The server id is read once. */
class EcoBitsSettings(private val plugin: EcoPlugin) {
    val serverId: String = plugin.configYml.getString("server-id")

    /** Suffixes for shortened amounts, by power of a thousand. */
    val shortcuts: List<String>
        get() = plugin.configYml.getStrings("shortcuts")

    val isPayCommandEnabled: Boolean
        get() = plugin.configYml.getBool("pay-command")

    val isLeaderboardEnabled: Boolean
        get() = plugin.configYml.getBool("leaderboard.enabled")

    /** Shown as the maximum of a currency without one. */
    val noMaximum: String
        get() = plugin.langYml.getFormattedString("infinity")

    /** Shown for a leaderboard position nobody holds. */
    val emptyPosition: String
        get() = plugin.langYml.getString("top.empty-position").formatEco()
}
