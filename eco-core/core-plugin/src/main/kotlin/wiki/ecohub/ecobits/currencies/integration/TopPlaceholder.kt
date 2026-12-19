package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.api.currency.BalanceStyle
import wiki.ecohub.ecobits.currencies.service.BalanceService
import wiki.ecohub.ecobits.currencies.service.CurrencyService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.RegistrablePlaceholder
import java.util.regex.Matcher
import java.util.regex.Pattern

/** `%ecobits_top_<currency>_<place>_<name|amount>[_<format>]%`. */
class TopPlaceholder(
    private val plugin: EcoPlugin,
    private val currencies: CurrencyService,
    private val balances: BalanceService,
    private val leaderboards: LeaderboardRegistrar,
    private val settings: EcoBitsSettings
) : RegistrablePlaceholder {
    override fun getPattern(): Pattern = PATTERN

    override fun getPlugin(): EcoPlugin = plugin

    override fun getValue(params: String, ctx: PlaceholderContext): String? {
        val matcher = PATTERN.matcher(params)

        return if (matcher.matches() && settings.isLeaderboardEnabled) valueOf(matcher) else null
    }

    private fun valueOf(matcher: Matcher): String? {
        val currency = currencies.getCurrency(matcher.group("currency"))
        val place = matcher.group("place").toIntOrNull()

        if (currency == null || place == null) {
            return null
        }

        val player = leaderboards.find(currency)?.getTop(place)?.player

        return when {
            player == null -> settings.emptyPosition
            matcher.group("type") == "name" -> PlayerUtils.getSavedDisplayName(player)
            else -> currency.format(balances.getBalance(player, currency), styleOf(matcher.group("format")))
        }
    }

    private fun styleOf(suffix: String?): BalanceStyle =
        BalanceStyle.entries.firstOrNull { it.suffix == suffix } ?: BalanceStyle.PLAIN

    private companion object {
        val PATTERN: Pattern = Pattern.compile(
            "top_(?<currency>[a-z0-9_]+)_(?<place>\\d+)_(?<type>name|amount)" +
                "(?:_(?<format>commas|formatted|raw|integer|short|formatted_short))?"
        )
    }
}
