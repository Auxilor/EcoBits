package wiki.ecohub.ecobits.currencies.model

import java.math.BigDecimal

/** A currency's names and its `format` and `format-short` templates. */
class CurrencyDisplay(
    val name: String,
    val symbol: String,
    /** Shown before this currency's messages instead of the plugin prefix; null for the plugin prefix. */
    val prefix: String?,
    val template: String,
    val shortTemplate: String,
    val amounts: AmountFormat
) {
    fun formatted(amount: BigDecimal): String = fillTokens(template, names(amounts.decimal(amount)))

    fun formattedShort(amount: BigDecimal): String = fillTokens(shortTemplate, names(amounts.short(amount)))

    private fun names(amount: String) = mapOf("amount" to amount, "currency" to name, "symbol" to symbol)
}

/** [text] with each `%token%` in [values] replaced, in order. */
fun fillTokens(text: String, values: Map<String, String>): String =
    values.entries.fold(text) { filled, (token, value) -> filled.replace(oldValue = "%$token%", newValue = value) }
