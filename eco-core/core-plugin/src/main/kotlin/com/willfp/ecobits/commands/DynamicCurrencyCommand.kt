package com.willfp.ecobits.commands

import com.willfp.eco.core.command.impl.PluginCommand
import com.willfp.ecobits.currencies.Currency
import com.willfp.ecobits.plugin
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.permissions.Permission
import org.bukkit.permissions.PermissionDefault

class DynamicCurrencyCommand(
    label: String,
    val currency: Currency
) : PluginCommand(
    plugin,
    label,
    "ecobits.command.${currency.id}",
    false
) {
    private val balanceCommand = if (this.currency.hasShortBalanceCommand) CommandBalance(this.currency)
        else null

    init {
        if (Bukkit.getPluginManager().getPermission("ecobits.command.${currency.id}") == null) {
            Permission(
                "ecobits.command.${currency.id}",
                "Allows the use of the ${currency.id} currency commands",
                PermissionDefault.TRUE
            ).apply {
                Bukkit.getPluginManager().getPermission("ecobits.command.*")?.let { addParent(it, true) }
                Bukkit.getPluginManager().addPermission(this)
            }
        }

        this.addSubcommand(CommandGive(currency))
            .addSubcommand(CommandGivesilent(currency))
            .addSubcommand(CommandGet(currency))
            .addSubcommand(CommandSet(currency))
            .addSubcommand(CommandReset(currency))
            .addSubcommand(CommandPay(currency))
            .addSubcommand(balanceCommand ?: CommandBalance(currency))
            .addSubcommand(CommandTake(currency))
            .addSubcommand(CommandTakesilent(currency))
            .addSubcommand(CommandTop(currency))
    }

    override fun onExecute(sender: CommandSender, args: MutableList<String>) {
        if (balanceCommand != null && sender is Player) {
            balanceCommand.onExecute(sender, args)
        } else {
            sender.sendMessage(
                plugin.langYml.getMessage("invalid-command")
            )
        }
    }
}
