package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.api.balance.PaymentResult
import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils
import java.math.BigDecimal

internal fun CommandBuilder<CommandSender>.payCommand(services: CurrencyCommandServices, fixed: Currency?) =
    playerSubcommand(
        name = "pay",
        permission = "ecobits.command.pay"
    ) {
        executes {
            pay(services, fixed)
        }

        completes {
            payCompletions(services, fixed)
        }
    }

internal fun CommandContext<Player>.pay(services: CurrencyCommandServices, fixed: Currency?) {
    val recipient = knownPlayer(0)

    if (recipient.uniqueId == sender.uniqueId) {
        fail("invalid-player")
    }

    val currency = currency(services, fixed, 1) { it.options.isPayable }
    val amount = amount(currency, amountIndex(fixed), positive = true)
    val messages = services.messages

    when (services.balances.pay(sender, recipient, currency, amount)) {
        PaymentResult.PAID -> notifyPaid(services, recipient, currency, amount)
        PaymentResult.CANNOT_AFFORD -> sender.sendMessage(messages.message("cannot-afford", currency))
        PaymentResult.OVER_MAX -> sender.sendMessage(messages.message("too-much", currency))
        PaymentResult.CANCELLED -> Unit
    }
}

private fun CommandContext<Player>.notifyPaid(
    services: CurrencyCommandServices,
    recipient: OfflinePlayer,
    currency: Currency,
    amount: BigDecimal
) {
    val messages = services.messages

    recipient.player?.sendMessage(
        messages.withAmount(
            messages.raw("received-money", currency),
            amount,
            currency,
            PlayerUtils.getSavedDisplayName(sender)
        )
    )

    sender.sendMessage(
        messages.withAmount(
            messages.raw("paid-player", currency),
            amount,
            currency,
            PlayerUtils.getSavedDisplayName(recipient)
        )
    )
}

internal fun CommandContext<*>.payCompletions(services: CurrencyCommandServices, fixed: Currency?): List<String> =
    amountCommandCompletions(services, fixed, services.currencies.getCurrencies().filter { it.options.isPayable })
