package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.CommandFailure
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils
import java.math.BigDecimal

private class Adjustment(val player: OfflinePlayer, val currency: Currency, val amount: BigDecimal)

/**
 * give / take, and their silent versions, which send nothing at all.
 */
internal fun CommandBuilder<CommandSender>.adjustCommand(
    services: CurrencyCommandServices,
    name: String,
    fixed: Currency?,
    silent: Boolean,
    negative: Boolean
) = subcommand(name = name, permission = "ecobits.command.$name") {
    executes {
        val adjustment = try {
            adjust(services, fixed, negative)
        } catch (failure: CommandFailure) {
            if (silent) null else throw failure
        }

        if (adjustment != null && !silent) {
            notifyAdjusted(services, adjustment, negative)
        }
    }

    completes {
        amountCommandCompletions(services, fixed)
    }
}

private fun CommandContext<CommandSender>.adjust(
    services: CurrencyCommandServices,
    fixed: Currency?,
    negative: Boolean
): Adjustment {
    val player = knownPlayer(0)
    val currency = currency(services, fixed, 1)
    val amount = amount(currency, amountIndex(fixed), positive = true)

    if (negative) {
        services.balances.takeBalance(player, currency, amount)
    } else {
        services.balances.giveBalance(player, currency, amount)
    }

    return Adjustment(player, currency, amount)
}

private fun CommandContext<CommandSender>.notifyAdjusted(
    services: CurrencyCommandServices,
    adjustment: Adjustment,
    negative: Boolean
) {
    val (senderKey, playerKey) = if (negative) {
        "took-currency" to "lost-currency"
    } else {
        "gave-currency" to "received-currency"
    }

    val player = adjustment.player
    val currency = adjustment.currency
    val messages = services.messages

    sender.sendMessage(
        messages.withAmount(
            messages.raw(senderKey, currency),
            adjustment.amount,
            currency,
            PlayerUtils.getSavedDisplayName(player)
        )
    )

    player.player?.sendMessage(
        messages.withAmount(messages.raw(playerKey, currency), adjustment.amount, currency)
    )
}
