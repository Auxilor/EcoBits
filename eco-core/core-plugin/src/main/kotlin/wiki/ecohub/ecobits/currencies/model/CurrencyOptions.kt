package wiki.ecohub.ecobits.currencies.model

/** A currency's switches and its own commands. */
data class CurrencyOptions(
    val isPayable: Boolean,
    val isRegisteredWithVault: Boolean,
    /** Kept per server instead of synced, under `<server-id>_<id>`. */
    val isLocal: Boolean,
    /** If running a currency command bare shows the player their balance. */
    val hasShortBalanceCommand: Boolean,
    val commands: List<String>
)
