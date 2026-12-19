package wiki.ecohub.ecobits.api.currency

/** A currency's switches and commands, from its config. */
data class CurrencySettings(
    /** `payable`: if players can pay each other with `/ecobits pay`. */
    val isPayable: Boolean,
    /** `vault`. */
    val isRegisteredWithVault: Boolean,
    /** `local`: if balances stay on this server instead of syncing, under the server id. */
    val isLocal: Boolean,
    /** `balance-shorthand`: if running one of [commands] bare shows the player their balance. */
    val hasBalanceShorthand: Boolean,
    /** `commands`: the currency's own command labels, such as `/crystals`. */
    val commands: List<String>
)
