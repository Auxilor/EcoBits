package wiki.ecohub.ecobits.currencies.model

import wiki.ecohub.ecobits.api.balance.PaymentResult
import java.math.BigDecimal

/** The balances and amounts a currency allows. */
data class CurrencyLimits(
    val default: BigDecimal,
    /** Null for no maximum. */
    val max: BigDecimal?,
    val isDecimal: Boolean,
    /** Null for no limit on decimal places. */
    val maxDecimals: Int?
) {
    /** If [amount] has no more decimal places than the currency allows. */
    fun accepts(amount: BigDecimal): Boolean {
        if (!isDecimal) {
            return !amount.hasDecimals()
        }

        return maxDecimals == null || amount.numOfDecimals() <= maxDecimals
    }

    /** If a balance of [balance] is within the maximum. */
    fun fits(balance: BigDecimal): Boolean = max == null || balance <= max

    /** [balance] clamped between zero and the maximum. */
    fun coerce(balance: BigDecimal): BigDecimal =
        if (max == null) balance.coerceAtLeast(BigDecimal.ZERO) else balance.coerceIn(BigDecimal.ZERO..max)

    /** What paying [amount] from [senderBalance] does, when the recipient would end on [recipientBalance]. */
    fun payment(senderBalance: BigDecimal, recipientBalance: BigDecimal, amount: BigDecimal): PaymentResult =
        when {
            senderBalance < amount -> PaymentResult.CANNOT_AFFORD
            !fits(recipientBalance) -> PaymentResult.OVER_MAX
            else -> PaymentResult.PAID
        }
}
