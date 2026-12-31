package wiki.ecohub.ecobits.currencies.model

import java.math.BigDecimal
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols

/**
 * How a currency writes a bare number, in full and shortened with the configured suffixes.
 * Safe to use from any thread.
 */
class AmountFormat(
    /** `decimal-format`, as configured. */
    val decimalPattern: String,
    /** `decimal-format-short`, as configured. */
    val shortDecimalPattern: String,
    private val shortcuts: List<String>,
    symbols: DecimalFormatSymbols = DecimalFormatSymbols.getInstance()
) {
    private val decimalFormat = DecimalFormat(decimalPattern, symbols)

    private val shortDecimalFormat = DecimalFormat(shortDecimalPattern, symbols)

    fun decimal(amount: BigDecimal): String = decimalFormat.write(amount.stripTrailingZeros())

    fun short(amount: BigDecimal): String {
        val numValue = amount.toLong()
        val magnitude = thousandsMagnitude(numValue)

        return if (magnitude in 1 until shortcuts.size) {
            shortDecimalFormat.write(numValue / thousandsDivisor(magnitude)) + shortcuts[magnitude]
        } else {
            shortDecimalFormat.write(numValue)
        }
    }

    private fun DecimalFormat.write(number: Number): String = synchronized(this) { format(number) }
}
