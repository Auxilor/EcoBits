package com.willfp.ecobits.currencies.ui

import com.willfp.ecobits.currencies.service.Currency
import wiki.ecohub.math.formatWithCommas
import java.math.BigDecimal

/**
 * Every way a balance is written in placeholders and `/ecobits top`, by suffix.
 * The blank suffix is the plain amount.
 */
object BalanceFormats {
    val suffixes = listOf("", "short", "formatted", "formatted_short", "commas", "raw", "integer")

    fun format(suffix: String?, amount: BigDecimal, currency: Currency): String = when (suffix) {
        "short" -> currency.display.amounts.short(amount)
        "formatted" -> currency.display.formatted(amount)
        "formatted_short" -> currency.display.formattedShort(amount)
        "commas" -> amount.formatWithCommas()
        "raw" -> amount.toPlainString()
        "integer" -> amount.toInt().toString()
        else -> currency.display.amounts.decimal(amount)
    }
}
