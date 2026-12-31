package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.api.currency.BalanceStyle
import wiki.ecohub.ecobits.core.placeholders.PlaceholderSource
import wiki.ecohub.ecobits.currencies.service.BalanceService
import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.ecobits.currencies.service.CurrencyService
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.OfflinePlayerPlaceholder
import wiki.ecohub.ui.placeholder.type.PlayerlessPlaceholder

/** `%ecobits_<id>%` and its variants for every currency, and the top placeholders. */
class CurrencyPlaceholders(
    private val currencies: CurrencyService,
    private val balances: BalanceService,
    private val top: TopPlaceholder,
    private val settings: EcoBitsSettings
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> =
        currencies.getCurrencies().flatMap { balancePlaceholders(plugin, it) + infoPlaceholders(plugin, it) } + top

    private fun balancePlaceholders(plugin: EcoPlugin, currency: Currency): List<Placeholder> =
        BalanceStyle.entries.map { style ->
            val identifier = if (style.suffix.isEmpty()) currency.id else "${currency.id}_${style.suffix}"

            OfflinePlayerPlaceholder(plugin, identifier) {
                currency.format(balances.getBalance(it, currency), style)
            }
        }

    private fun infoPlaceholders(plugin: EcoPlugin, currency: Currency): List<Placeholder> = listOf(
        PlayerlessPlaceholder(plugin, "${currency.id}_name") { currency.name },
        PlayerlessPlaceholder(plugin, "${currency.id}_max") { currency.rules.max?.toString() ?: settings.noMaximum },
        PlayerlessPlaceholder(plugin, "${currency.id}_symbol") { currency.symbol }
    )
}
