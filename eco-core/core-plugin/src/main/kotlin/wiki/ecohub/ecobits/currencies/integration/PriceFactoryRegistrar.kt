package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.core.price.Prices

/** Owns the price factory of every currency. */
class PriceFactoryRegistrar(private val balances: BalancesManager) {
    private var factories = emptyList<CurrencyPriceFactory>()

    fun update(currencies: List<Currency>) {
        factories.forEach { Prices.unregisterPriceFactory(it) }
        factories = currencies.map { CurrencyPriceFactory(it, balances) }
        factories.forEach { Prices.registerPriceFactory(it) }
    }
}
