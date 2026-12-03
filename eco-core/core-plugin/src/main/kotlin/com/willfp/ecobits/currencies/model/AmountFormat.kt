package com.willfp.ecobits.currencies.model

import java.math.BigDecimal
import java.text.DecimalFormat

/** How a currency writes a bare number, in full and shortened with the configured suffixes. */
class AmountFormat(
    private val decimalFormat: DecimalFormat,
    private val shortDecimalFormat: DecimalFormat,
    private val shortcuts: List<String>
) {
    fun decimal(amount: BigDecimal): String = decimalFormat.format(amount.stripTrailingZeros())

    fun short(amount: BigDecimal): String {
        val numValue = amount.toLong()
        val magnitude = thousandsMagnitude(numValue)

        return if (magnitude in 1 until shortcuts.size) {
            shortDecimalFormat.format(numValue / thousandsDivisor(magnitude)) + shortcuts[magnitude]
        } else {
            shortDecimalFormat.format(numValue)
        }
    }
}
