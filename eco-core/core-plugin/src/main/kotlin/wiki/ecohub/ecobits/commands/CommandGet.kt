package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils

internal fun CommandBuilder<CommandSender>.getCommand(services: CurrencyCommandServices, fixed: Currency?) = subcommand(
    name = "get",
    permission = "ecobits.command.get"
) {
    executes {
        val player = knownPlayer(0)
        val currency = currency(services, fixed, 1)

        sender.sendMessage(
            services.messages.withAmount(
                services.messages.raw("other-balance", currency),
                services.balances.getBalance(player, currency),
                currency,
                PlayerUtils.getSavedDisplayName(player)
            )
        )
    }

    completes {
        when {
            args.size == 1 -> playerNames()
            fixed == null && args.size == 2 -> currencyIds(services)
            else -> emptyList()
        }
    }
}
