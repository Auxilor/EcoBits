package com.willfp.ecobits.commands

import com.willfp.ecobits.currencies.service.Currency
import org.bukkit.entity.Player
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.plugin.EcoPlugin

/**
 * Owns each currency's own commands and the `/pay` shortcut for the Vault currency.
 * With `balance-shorthand`, running a currency command bare shows a player their balance.
 */
class CurrencyCommandRegistrar(
    private val plugin: EcoPlugin,
    private val services: CurrencyCommandServices
) {
    private var commands = emptyList<EcoCommand>()

    private var payShortcut: EcoCommand? = null

    fun update(currencies: List<Currency>) {
        commands.forEach { it.unregister() }
        commands = currencies.flatMap { currency -> currency.options.commands.map { currencyCommand(it, currency) } }
        commands.forEach { it.register() }

        payShortcut?.unregister()
        payShortcut = currencies.firstOrNull { it.options.isRegisteredWithVault }
            ?.takeIf { services.settings.isPayCommandEnabled }
            ?.let { payShortcutCommand(it) }
        payShortcut?.register()
    }

    private fun currencyCommand(label: String, currency: Currency): EcoCommand =
        plugin.command(name = label, permission = "ecobits.command.${currency.id}") {
            currencySubcommands(services, currency)

            executes {
                val player = sender as? Player

                if (player == null || !currency.options.hasShortBalanceCommand) {
                    fail("invalid-command")
                }

                sendBalance(services, player, currency)
            }
        }

    private fun payShortcutCommand(currency: Currency): EcoCommand =
        plugin.playerCommand(name = "pay", permission = "ecobits.command.pay") {
            executes {
                pay(services, currency)
            }

            completes {
                payCompletions(services, currency)
            }
        }
}
