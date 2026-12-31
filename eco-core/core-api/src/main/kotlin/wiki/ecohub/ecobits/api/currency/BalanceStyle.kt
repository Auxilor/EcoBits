package wiki.ecohub.ecobits.api.currency

/** The ways a balance is written, by placeholder suffix. */
enum class BalanceStyle(
    /** The placeholder suffix, empty for none. */
    val suffix: String
) {
    /** `decimal-format`. */
    PLAIN(""),

    /** `decimal-format-short`, with the `shortcuts` suffix. */
    SHORT("short"),

    /** The `format` template. */
    FORMATTED("formatted"),

    /** The `format-short` template. */
    FORMATTED_SHORT("formatted_short"),

    /** Digits grouped with commas. */
    COMMAS("commas"),

    /** Every digit, no formatting. */
    RAW("raw"),

    /** Decimal places dropped. */
    INTEGER("integer")
}
