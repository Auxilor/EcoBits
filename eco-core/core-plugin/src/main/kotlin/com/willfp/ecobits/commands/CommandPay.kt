package com.willfp.ecobits.commands

import com.willfp.ecobits.currencies.model.PaymentResult
import com.willfp.ecobits.currencies.service.Currency
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.CommandContext
import wiki.ecohub.core.command.knownPlayer
import wiki.ecohub.game.entity.player.PlayerUtils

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

    val result = services.balances.pay(sender, recipient, currency, amount)

    if (result != PaymentResult.PAID) {
        val key = if (result == PaymentResult.CANNOT_AFFORD) "cannot-afford" else "too-much"
        sender.sendMessage(messages.message(key, currency))
        return
    }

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
