package com.willfp.ecobits.currencies.service

import com.willfp.ecobits.api.currency.CurrenciesManager

/** The currencies loaded from `config.yml`, swapped whole on each reload. */
class CurrencyService : CurrenciesManager {
    @Volatile
    private var byId = emptyMap<String, Currency>()

    override fun getCurrencies(): List<Currency> = byId.values.toList()

    override fun getCurrency(id: String): Currency? = byId[id]

    /** Replaces every currency; a later currency with the same id wins. */
    fun replace(currencies: List<Currency>) {
        byId = currencies.associateBy { it.id }
    }
}
