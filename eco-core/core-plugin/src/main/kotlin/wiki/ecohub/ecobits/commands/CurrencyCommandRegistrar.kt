package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.playerCommand
import wiki.ecohub.core.platform.registerPermission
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
        payShortcut = services.currencies.getVaultCurrency()
            ?.takeIf { services.settings.isPayCommandEnabled }
            ?.let { payShortcutCommand(it) }
        payShortcut?.register()
    }

    /**
     * Lets everyone use the commands of [currencies] unless their permission is already declared.
     *
     * Not part of [update], which can run before the server has registered the permissions in `plugin.yml`:
     * a currency named like a subcommand would then replace the default of that subcommand.
     */
    fun allowByDefault(currencies: List<Currency>) {
        val permissions = Bukkit.getPluginManager()

        currencies.filter { permissions.getPermission(permissionOf(it)) == null }.forEach { currency ->
            permissions.registerPermission(
                permission = Permission(
                    permissionOf(currency),
                    "Allows the use of the ${currency.id} currency commands",
                    PermissionDefault.TRUE
                ),
                parent = permissions.getPermission("ecobits.command.*")
            )
        }
    }

    private fun permissionOf(currency: Currency): String = "ecobits.command.${currency.id}"

    private fun currencyCommand(label: String, currency: Currency): EcoCommand =
        plugin.command(name = label, permission = permissionOf(currency)) {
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
