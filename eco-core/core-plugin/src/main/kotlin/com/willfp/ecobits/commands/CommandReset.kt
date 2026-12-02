package com.willfp.ecobits.commands

import com.willfp.ecobits.currencies.Currencies
import com.willfp.ecobits.currencies.Currency
import com.willfp.ecobits.currencies.setBalance
import com.willfp.ecobits.currencies.withCurrencyPlaceholders
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.data.playerbase.forEachSavedPlayerOwned
import wiki.ecohub.game.entity.player.PlayerUtils

internal fun CommandBuilder<CommandSender>.resetCommand(fixed: Currency?) = subcommand(
    name = "reset",
    permission = "ecobits.command.reset"
) {
    executes {
        if (argument(0, "must-specify-player").equals("all", true)) {
            resetAllPlayers(resetCurrency(fixed))
        } else {
            resetPlayer(fixed)
        }
    }

    completes {
        when {
            args.size == 1 -> Bukkit.getOfflinePlayers().mapNotNull { it.name } + "all"
            fixed == null && args.size == 2 -> Currencies.values().map { it.id }
            else -> emptyList()
        }
    }
}

private fun CommandContext<CommandSender>.resetPlayer(fixed: Currency?) {
    val player = knownPlayer(0)
    val currency = resetCurrency(fixed)

    player.setBalance(currency, currency.default)

    if (player.name != null) {
        sender.sendMessage(
            currencyMessage("reset-currency", currency)
                .withCurrencyPlaceholders(currency.default, currency, PlayerUtils.getSavedDisplayName(player))
        )
    }
}

private fun CommandContext<CommandSender>.resetCurrency(fixed: Currency?): Currency =
    fixed ?: args.getOrNull(1)?.let { Currencies.getByID(it.lowercase()) } ?: fail("invalid-currency")

private fun CommandContext<CommandSender>.resetAllPlayers(currency: Currency) {
    forEachSavedPlayerOwned(
        plugin,
        "Failed to reset ${currency.id} for every player",
        then = {
            sender.sendMessage(
                currencyMessage("reset-all-currency", currency).withCurrencyPlaceholders(currency.default, currency)
            )
        }
    ) { player -> player.setBalance(currency, currency.default) }
}
