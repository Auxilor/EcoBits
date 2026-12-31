package wiki.ecohub.ecobits.currencies.service

import wiki.ecohub.ecobits.api.currency.BalanceLimits
import wiki.ecohub.ecobits.api.currency.BalanceStyle
import wiki.ecohub.ecobits.api.currency.Currency as CurrencyApi
import wiki.ecohub.ecobits.api.currency.CurrencyFormat
import wiki.ecohub.ecobits.api.currency.CurrencySettings
import wiki.ecohub.ecobits.currencies.model.CurrencyDisplay
import wiki.ecohub.ecobits.currencies.model.CurrencyLimits
import wiki.ecohub.ecobits.currencies.model.CurrencyOptions
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.math.formatWithCommas
import java.math.BigDecimal

/** One currency from `config.yml`. Balances are in the balance store, not here. */
class Currency(
    override val id: String,
    val display: CurrencyDisplay,
    val rules: CurrencyLimits,
    val options: CurrencyOptions,
    val key: PersistentDataKey<BigDecimal>
) : CurrencyApi {
    override val name: String
        get() = display.name

    override val symbol: String
        get() = display.symbol

    override val prefix: String?
        get() = display.prefix

    override val limits: BalanceLimits
        get() = BalanceLimits(
            defaultBalance = rules.default,
            maxBalance = rules.max,
            isDecimal = rules.isDecimal,
            maxDecimals = rules.maxDecimals
        )

    override val settings: CurrencySettings
        get() = CurrencySettings(
            isPayable = options.isPayable,
            isRegisteredWithVault = options.isRegisteredWithVault,
            isLocal = options.isLocal,
            hasBalanceShorthand = options.hasShortBalanceCommand,
            commands = options.commands
        )

    override val format: CurrencyFormat
        get() = CurrencyFormat(
            template = display.template,
            shortTemplate = display.shortTemplate,
            decimalPattern = display.amounts.decimalPattern,
            shortDecimalPattern = display.amounts.shortDecimalPattern
        )

    override fun format(amount: BigDecimal, style: BalanceStyle): String = when (style) {
        BalanceStyle.PLAIN -> display.amounts.decimal(amount)
        BalanceStyle.SHORT -> display.amounts.short(amount)
        BalanceStyle.FORMATTED -> display.formatted(amount)
        BalanceStyle.FORMATTED_SHORT -> display.formattedShort(amount)
        BalanceStyle.COMMAS -> amount.formatWithCommas()
        BalanceStyle.RAW -> amount.toPlainString()
        BalanceStyle.INTEGER -> amount.toInt().toString()
    }

    override fun accepts(amount: BigDecimal): Boolean = rules.accepts(amount)

    override fun equals(other: Any?): Boolean = other is Currency && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
