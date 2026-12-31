package wiki.ecohub.ecobits.currencies.service

import wiki.ecohub.ecobits.api.currency.CurrenciesManager
import wiki.ecohub.ecobits.api.currency.Currency as CurrencyApi
import wiki.ecohub.ecobits.currencies.integration.EcoBitsSettings

/** The currencies loaded from `config.yml`, swapped whole on each reload. */
class CurrencyService(private val settings: EcoBitsSettings) : CurrenciesManager {
    @Volatile
    private var byId = emptyMap<String, Currency>()

    override fun getCurrencies(): List<Currency> = byId.values.toList()

    override fun getCurrency(id: String): Currency? = byId[id]

    override fun getVaultCurrency(): Currency? = byId.values.firstOrNull { it.options.isRegisteredWithVault }

    override fun getServerId(): String = settings.serverId

    override fun getShortcuts(): List<String> = settings.shortcuts

    override fun isPayCommandEnabled(): Boolean = settings.isPayCommandEnabled

    /** Replaces every currency; a later currency with the same id wins. */
    fun replace(currencies: List<Currency>) {
        byId = currencies.associateBy { it.id }
    }

    fun resolve(currency: CurrencyApi): Currency =
        currency as? Currency ?: requireNotNull(byId[currency.id]) { "Unknown currency ${currency.id}" }
}
