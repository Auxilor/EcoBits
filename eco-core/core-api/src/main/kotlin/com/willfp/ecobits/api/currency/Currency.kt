package com.willfp.ecobits.api.currency

import java.math.BigDecimal

interface Currency {
    val id: String

    /** Colours applied. */
    val name: String

    /** Colours applied. */
    val symbol: String

    /** Shown before this currency's messages; null when it uses the plugin prefix. */
    val prefix: String?

    val limits: BalanceLimits

    val settings: CurrencySettings

    val format: CurrencyFormat

    /** [amount] written in [style], as the `%ecobits_<id>_<style>%` placeholders write balances. */
    fun format(amount: BigDecimal, style: BalanceStyle): String

    /** If [amount] has no more decimal places than this currency allows, as commands check. */
    fun accepts(amount: BigDecimal): Boolean
}
