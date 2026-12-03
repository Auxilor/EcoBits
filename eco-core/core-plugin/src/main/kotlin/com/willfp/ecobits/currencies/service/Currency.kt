package com.willfp.ecobits.currencies.service

import com.willfp.ecobits.api.currency.Currency as CurrencyApi
import com.willfp.ecobits.currencies.model.CurrencyDisplay
import com.willfp.ecobits.currencies.model.CurrencyLimits
import com.willfp.ecobits.currencies.model.CurrencyOptions
import wiki.ecohub.data.PersistentDataKey
import java.math.BigDecimal

/** One currency from `config.yml`. Balances are in the balance store, not here. */
class Currency(
    override val id: String,
    val display: CurrencyDisplay,
    val limits: CurrencyLimits,
    val options: CurrencyOptions,
    val key: PersistentDataKey<BigDecimal>
) : CurrencyApi {
    override val name: String
        get() = display.name

    override val symbol: String
        get() = display.symbol

    override fun equals(other: Any?): Boolean = other is Currency && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
