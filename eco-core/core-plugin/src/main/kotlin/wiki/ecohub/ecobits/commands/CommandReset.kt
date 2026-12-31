package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils

internal fun CommandBuilder<CommandSender>.resetCommand(services: CurrencyCommandServices, fixed: Currency?) =
    subcommand(
        name = "reset",
        permission = "ecobits.command.reset"
    ) {
        executes {
            if (argument(0, "must-specify-player").equals("all", true)) {
                resetAllPlayers(services, resetCurrency(services, fixed))
            } else {
                resetPlayer(services, fixed)
            }
        }

        completes {
            when {
                args.size == 1 -> Bukkit.getOfflinePlayers().mapNotNull { it.name } + "all"
                fixed == null && args.size == 2 -> currencyIds(services)
                else -> emptyList()
            }
        }
    }

private fun CommandContext<CommandSender>.resetPlayer(services: CurrencyCommandServices, fixed: Currency?) {
    val player = knownPlayer(0)
    val currency = resetCurrency(services, fixed)
    val default = currency.rules.default

    services.balances.resetBalance(player, currency)

    if (player.name != null) {
        sender.sendMessage(
            services.messages.withAmount(
                services.messages.raw("reset-currency", currency),
                default,
                currency,
                PlayerUtils.getSavedDisplayName(player)
            )
        )
    }
}

private fun CommandContext<CommandSender>.resetCurrency(services: CurrencyCommandServices, fixed: Currency?): Currency =
    fixed ?: args.getOrNull(1)?.let { services.currencies.getCurrency(it.lowercase()) } ?: fail("invalid-currency")

private fun CommandContext<CommandSender>.resetAllPlayers(services: CurrencyCommandServices, currency: Currency) {
    services.balances.resetAllBalances(currency) {
        sender.sendMessage(
            services.messages.withAmount(
                services.messages.raw("reset-all-currency", currency),
                currency.rules.default,
                currency
            )
        )
    }
}
