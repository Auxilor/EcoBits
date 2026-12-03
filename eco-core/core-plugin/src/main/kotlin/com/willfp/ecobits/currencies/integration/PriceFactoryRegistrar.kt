package com.willfp.ecobits.currencies.integration

import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.Currency
import wiki.ecohub.core.price.Prices

/** Owns the price factory of every currency. */
class PriceFactoryRegistrar(private val balances: BalanceService) {
    private var factories = emptyList<CurrencyPriceFactory>()

    fun update(currencies: List<Currency>) {
        factories.forEach { Prices.unregisterPriceFactory(it) }
        factories = currencies.map { CurrencyPriceFactory(it, balances) }
        factories.forEach { Prices.registerPriceFactory(it) }
    }
}
