package wiki.ecohub.ecobits.api.balance

import wiki.ecohub.ecobits.api.event.CurrencyPayEvent

/** The outcome of [BalancesManager.pay]. */
enum class PaymentResult {
    /** The amount was moved. */
    PAID,

    /** The payer has less than the amount. */
    CANNOT_AFFORD,

    /** The recipient would go past the currency's maximum. */
    OVER_MAX,

    /** A [CurrencyPayEvent] listener cancelled it. */
    CANCELLED
}
