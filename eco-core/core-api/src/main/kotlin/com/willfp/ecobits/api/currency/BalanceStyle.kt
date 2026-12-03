package com.willfp.ecobits.api.currency

/** The ways a balance is written, by placeholder suffix. */
enum class BalanceStyle(val suffix: String) {
    /** `decimal-format`. */
    PLAIN(""),

    /** `decimal-format-short`, with the `shortcuts` suffix. */
    SHORT("short"),

    /** The `format` template. */
    FORMATTED("formatted"),

    /** The `format-short` template. */
    FORMATTED_SHORT("formatted_short"),

    COMMAS("commas"),

    /** Every digit, no formatting. */
    RAW("raw"),

    /** Decimal places dropped. */
    INTEGER("integer")
}
