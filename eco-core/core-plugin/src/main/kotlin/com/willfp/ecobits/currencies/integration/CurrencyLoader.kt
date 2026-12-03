package com.willfp.ecobits.currencies.integration

import com.willfp.ecobits.core.persistence.BalanceKeys
import com.willfp.ecobits.currencies.model.AmountFormat
import com.willfp.ecobits.currencies.model.CurrencyDisplay
import com.willfp.ecobits.currencies.model.CurrencyLimits
import com.willfp.ecobits.currencies.model.CurrencyOptions
import com.willfp.ecobits.currencies.service.Currency
import wiki.ecohub.config.Config
import java.text.DecimalFormat

/** Reads the `currencies` list in `config.yml`. */
class CurrencyLoader(
    private val keys: BalanceKeys,
    private val settings: EcoBitsSettings
) {
    fun loadAll(config: Config): List<Currency> = config.getSubsections("currencies").map { load(it) }

    private fun load(config: Config): Currency {
        val limits = limits(config)
        val options = options(config)

        return Currency(
            id = config.getString("id"),
            display = display(config),
            limits = limits,
            options = options,
            key = keys.balance(config.getString("id"), options.isLocal, limits.default)
        )
    }

    private fun display(config: Config) = CurrencyDisplay(
        name = config.getFormattedString("name"),
        symbol = config.getFormattedString("symbol"),
        prefix = if (config.has("prefix")) config.getFormattedString("prefix").ifBlank { null } else null,
        template = config.getFormattedString("format"),
        shortTemplate = config.getFormattedString("format-short"),
        amounts = AmountFormat(
            decimalFormat = DecimalFormat(config.getString("decimal-format")),
            shortDecimalFormat = DecimalFormat(config.getString("decimal-format-short")),
            shortcuts = settings.shortcuts
        )
    )

    private fun limits(config: Config) = CurrencyLimits(
        default = config.getDouble("default").toBigDecimal(),
        max = if (config.has("max") && config.getDouble("max") > 0) config.getDouble("max").toBigDecimal() else null,
        isDecimal = config.getBool("decimal"),
        maxDecimals = if (config.has("max-decimals") && config.getInt("max-decimals") > 0) {
            config.getInt("max-decimals")
        } else {
            null
        }
    )

    private fun options(config: Config) = CurrencyOptions(
        isPayable = config.getBool("payable"),
        isRegisteredWithVault = config.getBool("vault"),
        isLocal = config.getBool("local"),
        hasShortBalanceCommand = config.getBool("balance-shorthand"),
        commands = config.getStrings("commands")
    )
}
