package wiki.ecohub.ecobits.api.currency

/** How a currency writes amounts, from its config. */
data class CurrencyFormat(
    /** `format`, colours applied; `%amount%`, `%currency%` and `%symbol%` are filled in. */
    val template: String,
    /** `format-short`, colours applied. */
    val shortTemplate: String,
    /** `decimal-format`, a Java `DecimalFormat` pattern. */
    val decimalPattern: String,
    /** `decimal-format-short`, a Java `DecimalFormat` pattern. */
    val shortDecimalPattern: String
)
