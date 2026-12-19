package wiki.ecohub.ecobits.currencies.model

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

private const val MAX_EXACT_SCALE = 20

private const val LEGACY_TAIL_SCALE = 12

private val extensionSuffixes = charArrayOf(' ', 'k', 'M', 'B', 'T', 'P', 'E')

fun BigDecimal.hasDecimals(): Boolean =
    this.setScale(0, RoundingMode.CEILING) != this.setScale(0, RoundingMode.FLOOR)

fun BigDecimal.numOfDecimals(): Int {
    val plain = this.stripTrailingZeros().toPlainString()
    val index = plain.indexOf('.')
    return if (index < 0) 0 else plain.length - index - 1
}

/** Drops the long binary tail a balance saved as a double carries, past 20 decimals. */
fun BigDecimal.withoutDoubleTail(): BigDecimal =
    if (this.stripTrailingZeros().scale() > MAX_EXACT_SCALE) {
        this.setScale(LEGACY_TAIL_SCALE, RoundingMode.HALF_EVEN)
    } else {
        this
    }

/** The amount shortened with a fixed `k`, `M`, `B` suffix, as Vault shows it. */
fun BigDecimal.formatWithExtension(): String {
    val numValue = this.toLong()
    val magnitude = thousandsMagnitude(numValue)

    return if (magnitude in 1 until extensionSuffixes.size) {
        DecimalFormat("#0.0").format(numValue / thousandsDivisor(magnitude)) + extensionSuffixes[magnitude]
    } else {
        DecimalFormat("#,##0").format(numValue)
    }
}

private const val DIGITS_PER_THOUSAND = 3

private const val BASE_TEN = 10.0

/** How many thousands [value] spans, 0 below a thousand; negative or zero values give 0 or less. */
internal fun thousandsMagnitude(value: Long): Int {
    val digits = floor(log10(value.toDouble())).toInt()
    return if (digits >= DIGITS_PER_THOUSAND) digits / DIGITS_PER_THOUSAND else 0
}

internal fun thousandsDivisor(magnitude: Int): Double = BASE_TEN.pow((magnitude * DIGITS_PER_THOUSAND).toDouble())
