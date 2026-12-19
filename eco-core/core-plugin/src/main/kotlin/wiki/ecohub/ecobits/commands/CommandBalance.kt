package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.balanceCommand(services: CurrencyCommandServices, fixed: Currency?) =
    playerSubcommand(
        name = "balance",
        permission = "ecobits.command.balance"
    ) {
        executes {
            sendBalance(services, sender, currency(services, fixed, 0))
        }

        completes {
            if (fixed == null && args.size == 1) {
                currencyIds(services)
            } else {
                emptyList()
            }
        }
    }

internal fun sendBalance(services: CurrencyCommandServices, player: Player, currency: Currency) {
    player.sendMessage(services.messages.balance(player, services.balances.getBalance(player, currency), currency))
}
