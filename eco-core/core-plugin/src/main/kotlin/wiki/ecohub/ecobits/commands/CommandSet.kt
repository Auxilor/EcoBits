package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils

internal fun CommandBuilder<CommandSender>.setCommand(services: CurrencyCommandServices, fixed: Currency?) = subcommand(
    name = "set",
    permission = "ecobits.command.set"
) {
    executes {
        val player = knownPlayer(0)
        val currency = currency(services, fixed, 1)
        val amount = amount(currency, amountIndex(fixed), positive = false)

        services.balances.setBalance(player, currency, amount)

        sender.sendMessage(
            services.messages.withAmount(
                services.messages.raw("set-currency", currency),
                currency.rules.coerce(amount),
                currency,
                PlayerUtils.getSavedDisplayName(player)
            )
        )
    }

    completes {
        amountCommandCompletions(services, fixed)
    }
}
