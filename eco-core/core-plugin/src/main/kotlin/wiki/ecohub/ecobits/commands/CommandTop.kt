package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.ecobits.api.currency.BalanceStyle
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.modules.leaderboards.command.TopListing
import wiki.ecohub.modules.leaderboards.command.topSubcommand

/**
 * `top [currency] [page]`, the currency taken from [fixed] when it is set.
 *
 * Lines show each entry's exact balance, as the entry's double does not round-trip above 2^53.
 */
internal fun CommandBuilder<CommandSender>.topCommand(services: CurrencyCommandServices, fixed: Currency?) {
    topSubcommand(
        permission = "ecobits.command.top",
        invalidKey = "invalid-currency",
        ids = { if (fixed == null) currencyIds(services) else emptyList() },
        listing = { id ->
            if (fixed == null) services.currencies.getCurrency(id.lowercase())?.let { balances(services, it) } else null
        },
        defaultListing = fixed?.let { { balances(services, it) } },
        invalidPageKey = "invalid-amount",
        enabled = { services.settings.isLeaderboardEnabled }
    )
}

private fun balances(services: CurrencyCommandServices, currency: Currency) = TopListing(
    services.leaderboards.find(currency),
    mapOf("currency" to currency.name, "symbol" to currency.symbol)
) { entry ->
    val balance = services.balances.getBalance(entry.player, currency)

    BalanceStyle.entries.associate { style ->
        (if (style.suffix.isEmpty()) "balance" else "balance_${style.suffix}") to currency.format(balance, style)
    }
}
