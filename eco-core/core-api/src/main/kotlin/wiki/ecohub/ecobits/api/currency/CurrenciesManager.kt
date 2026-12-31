package wiki.ecohub.ecobits.api.currency

/** Every currency, and the plugin-wide settings in `config.yml`. */
interface CurrenciesManager {
    /** In the order they are listed in `config.yml`. */
    fun getCurrencies(): List<Currency>

    /**
     * Gets a currency.
     *
     * @param id The currency id.
     * @return The currency, or null if none has that id.
     */
    fun getCurrency(id: String): Currency?

    /** The first currency with `vault: true`, which the `/pay` shortcut uses; null for none. */
    fun getVaultCurrency(): Currency?

    /** `server-id`, which local currencies are saved under. */
    fun getServerId(): String

    /** `shortcuts`: the suffixes for shortened amounts, by power of a thousand. */
    fun getShortcuts(): List<String>

    /** `pay-command`: if `/pay` pays in the Vault currency. */
    fun isPayCommandEnabled(): Boolean
}
