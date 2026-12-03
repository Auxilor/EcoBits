package com.willfp.ecobits.api.currency

interface CurrenciesManager {
    /** In the order they are listed in `config.yml`. */
    fun getCurrencies(): List<Currency>

    fun getCurrency(id: String): Currency?
}
