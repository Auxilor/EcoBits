package wiki.ecohub.ecobits.api.currency

import java.math.BigDecimal

/** The balances and amounts a currency allows, from its config. */
data class BalanceLimits(
    /** `default`: the balance a player starts with. */
    val defaultBalance: BigDecimal,
    /** `max`; null for no maximum. */
    val maxBalance: BigDecimal?,
    /** `decimal`: if commands accept amounts with decimal places. */
    val isDecimal: Boolean,
    /** `max-decimals`: the most decimal places commands accept; null for no limit. */
    val maxDecimals: Int?
)
