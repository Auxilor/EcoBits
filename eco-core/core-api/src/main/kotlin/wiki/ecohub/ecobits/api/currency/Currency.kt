package wiki.ecohub.ecobits.api.currency

import java.math.BigDecimal

/** A currency from the `currencies` list in `config.yml`. */
interface Currency {
    /** The `id`. */
    val id: String

    /** Colours applied. */
    val name: String

    /** Colours applied. */
    val symbol: String

    /** Shown before this currency's messages; null when it uses the plugin prefix. */
    val prefix: String?

    /** The default, maximum and decimal settings for balances. */
    val limits: BalanceLimits

    /** If the currency can be paid, is local, is in Vault and has its own commands. */
    val settings: CurrencySettings

    /** How amounts of the currency are written. */
    val format: CurrencyFormat

    /** [amount] written in [style], as the `%ecobits_<id>_<style>%` placeholders write balances. */
    fun format(amount: BigDecimal, style: BalanceStyle): String

    /** If [amount] has no more decimal places than this currency allows, as commands check. */
    fun accepts(amount: BigDecimal): Boolean
}
