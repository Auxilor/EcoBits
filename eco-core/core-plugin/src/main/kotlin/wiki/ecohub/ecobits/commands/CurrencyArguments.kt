package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.core.command.CommandContext
import java.math.BigDecimal

internal val amountCompletions = listOf("1", "2", "3", "4", "5")

/**
 * The index of the amount argument: after the player, and after the currency unless the command
 * is bound to [fixed].
 */
internal fun amountIndex(fixed: Currency?): Int = if (fixed == null) 2 else 1

/**
 * [fixed], or the currency named by argument [index], passing [filter].
 */
internal fun CommandContext<*>.currency(
    services: CurrencyCommandServices,
    fixed: Currency?,
    index: Int,
    filter: (Currency) -> Boolean = { true }
): Currency {
    val currency = fixed ?: services.currencies.getCurrency(argument(index, "must-specify-currency").lowercase())
    return currency?.takeIf(filter) ?: fail("invalid-currency")
}

/**
 * The amount in argument [index], valid for [currency]; above zero when [positive].
 */
internal fun CommandContext<*>.amount(currency: Currency, index: Int, positive: Boolean): BigDecimal {
    val amount = argument(index, "must-specify-amount").toBigDecimalOrNull()
        ?.takeIf { !positive || it.signum() > 0 }
        ?: fail("invalid-amount")

    if (!currency.rules.accepts(amount)) {
        fail("invalid-amount")
    }

    return amount
}

/**
 * The ids of [currencies], every currency by default.
 */
internal fun currencyIds(
    services: CurrencyCommandServices,
    currencies: List<Currency> = services.currencies.getCurrencies()
): List<String> = currencies.map { it.id }

/**
 * Completions for `<player> [currency] <amount>`.
 */
internal fun CommandContext<*>.amountCommandCompletions(
    services: CurrencyCommandServices,
    fixed: Currency?,
    currencies: List<Currency> = services.currencies.getCurrencies()
): List<String> = when {
    args.size == 1 -> playerNames()
    fixed == null && args.size == 2 -> currencyIds(services, currencies)
    args.size == amountIndex(fixed) + 1 -> amountCompletions
    else -> emptyList()
}
