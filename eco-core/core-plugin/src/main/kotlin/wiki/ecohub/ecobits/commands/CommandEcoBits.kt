package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.ecoBitsCommand(services: CurrencyCommandServices) =
    command(name = "ecobits", permission = "ecobits.command.ecobits") {
        reloadSubcommand(
            "ecobits.command.reload",
            "count" to { services.currencies.getCurrencies().size }
        )
        currencySubcommands(services, null)
    }

/**
 * The currency subcommands, bound to [currency] or taking it as an argument when null.
 */
internal fun CommandBuilder<CommandSender>.currencySubcommands(services: CurrencyCommandServices, currency: Currency?) {
    adjustCommand(services, "give", currency, silent = false, negative = false)
    adjustCommand(services, "givesilent", currency, silent = true, negative = false)
    getCommand(services, currency)
    setCommand(services, currency)
    resetCommand(services, currency)
    payCommand(services, currency)
    balanceCommand(services, currency)
    adjustCommand(services, "take", currency, silent = false, negative = true)
    adjustCommand(services, "takesilent", currency, silent = true, negative = true)
    topCommand(services, currency)
}
