package com.willfp.ecobits.currencies.integration

import com.willfp.ecobits.core.placeholders.PlaceholderSource
import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.Currency
import com.willfp.ecobits.currencies.service.CurrencyService
import com.willfp.ecobits.currencies.ui.BalanceFormats
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecobits_<id>%` and its variants for every currency, and the top placeholders. */
class CurrencyPlaceholders(
    private val currencies: CurrencyService,
    private val balances: BalanceService,
    private val top: TopPlaceholder
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        currencies.getCurrencies().flatMap { balancePlaceholders(plugin, it) + infoPlaceholders(plugin, it) } + top

    private fun balancePlaceholders(plugin: EcoPlugin, currency: Currency): List<Placeholder> =
        BalanceFormats.suffixes.map { suffix ->
            PlayerPlaceholder(plugin, if (suffix.isEmpty()) currency.id else "${currency.id}_$suffix") {
                BalanceFormats.format(suffix, balances.getBalance(it, currency), currency)
            }
        }

    private fun infoPlaceholders(plugin: EcoPlugin, currency: Currency): List<Placeholder> = listOf(
        PlayerlessPlaceholder(plugin, "${currency.id}_name") { currency.name },
        PlayerlessPlaceholder(plugin, "${currency.id}_max") { currency.limits.max?.toString() ?: "null" },
        PlayerlessPlaceholder(plugin, "${currency.id}_symbol") { currency.symbol }
    )
}
