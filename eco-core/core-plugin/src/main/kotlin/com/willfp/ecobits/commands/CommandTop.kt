package com.willfp.ecobits.commands

import com.willfp.ecobits.currencies.Currencies
import com.willfp.ecobits.currencies.Currency
import com.willfp.ecobits.currencies.decimalFormat
import com.willfp.ecobits.currencies.decimalFormatShort
import com.willfp.ecobits.currencies.format
import com.willfp.ecobits.currencies.formatShort
import com.willfp.ecobits.currencies.getBalance
import com.willfp.ecobits.plugin
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.math.formatWithCommas
import wiki.ecohub.modules.leaderboards.TopListing
import wiki.ecohub.modules.leaderboards.topSubcommand

/**
 * `top [currency] [page]`, the currency taken from [fixed] when it is set.
 *
 * Lines show each entry's exact balance, as the entry's double does not round-trip above 2^53.
 */
internal fun CommandBuilder<CommandSender>.topCommand(fixed: Currency?) {
    topSubcommand(
        permission = "ecobits.command.top",
        invalidKey = "invalid-currency",
        ids = { if (fixed == null) Currencies.values().map { it.id } else emptyList() },
        listing = { id -> if (fixed == null) Currencies.getByID(id.lowercase())?.let(::balances) else null },
        defaultListing = fixed?.let { { balances(it) } },
        enabled = { plugin.configYml.getBool("leaderboard.enabled") }
    )
}

private fun balances(currency: Currency) = TopListing(
    currency.leaderboard,
    mapOf("currency" to currency.name, "symbol" to currency.symbol)
) { entry ->
    val balance = entry.player.getBalance(currency)

    mapOf(
        "balance" to balance.decimalFormat(currency),
        "balance_short" to balance.decimalFormatShort(currency),
        "balance_formatted" to balance.format(currency),
        "balance_formatted_short" to balance.formatShort(currency),
        "balance_commas" to balance.formatWithCommas(),
        "balance_raw" to balance.toPlainString(),
        "balance_integer" to balance.toInt().toString()
    )
}
