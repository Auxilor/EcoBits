package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboards
import wiki.ecohub.modules.leaderboards.placeholder.registerStandardPlaceholders
import java.math.BigDecimal

/** Owns each currency's balance leaderboard and its placeholders. Nothing is registered while leaderboards are off. */
class LeaderboardRegistrar(
    private val plugin: EcoPlugin,
    private val settings: EcoBitsSettings
) {
    @Volatile
    private var byCurrency = emptyMap<String, Leaderboard>()

    /** Null when leaderboards are off. */
    fun find(currency: Currency): Leaderboard? = byCurrency[currency.id]

    fun register(currencies: List<Currency>) {
        Leaderboards.unregisterAll(plugin)

        byCurrency = if (settings.isLeaderboardEnabled) {
            currencies.associate { it.id to register(it) }
        } else {
            emptyMap()
        }
    }

    private fun register(currency: Currency): Leaderboard =
        Leaderboards.ofKey(plugin, currency.id, currency.key).apply {
            registerStandardPlaceholders(
                plugin = plugin,
                prefix = "${currency.id}_leaderboard",
                emptyText = settings.emptyPosition
            ) { currency.display.amounts.decimal(BigDecimal.valueOf(it)) }
        }
}
