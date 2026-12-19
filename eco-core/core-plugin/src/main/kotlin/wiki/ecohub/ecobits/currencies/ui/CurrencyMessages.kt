package wiki.ecohub.ecobits.currencies.ui

import wiki.ecohub.ecobits.currencies.model.fillTokens
import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.entity.Player
import wiki.ecohub.config.lang.LangYml
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.entity.player.PlayerUtils
import wiki.ecohub.ui.text.StringUtils
import java.math.BigDecimal

/** Currency messages from the lang file, with the currency's own prefix when it has one. */
class CurrencyMessages(private val plugin: EcoPlugin) {
    fun message(
        key: String,
        currency: Currency,
        option: StringUtils.FormatOption = StringUtils.FormatOption.WITH_PLACEHOLDERS
    ): String {
        val prefix = currency.display.prefix ?: plugin.langYml.getPrefix()
        return prefix + plugin.langYml.getFormattedString("${LangYml.KEY_MESSAGES}.$key", option)
    }

    /** The message [key], placeholders left untranslated. */
    fun raw(key: String, currency: Currency): String =
        message(key, currency, StringUtils.FormatOption.WITHOUT_PLACEHOLDERS)

    /** Fills `%amount%` and its variants, `%currency%`, `%symbol%` and, when given, `%player%`. */
    fun withAmount(text: String, amount: BigDecimal, currency: Currency, player: String? = null): String {
        val values = amounts(amount, currency) + mapOf(
            "amount_raw" to amount.toPlainString(),
            "amount_integer" to amount.toInt().toString(),
            "currency" to currency.name,
            "symbol" to currency.symbol
        )

        return fillTokens(text, if (player == null) values else values + ("player" to player))
    }

    /** The `balance` message for [player]. */
    fun balance(player: Player, balance: BigDecimal, currency: Currency): String {
        val values = mapOf("player" to PlayerUtils.getSavedDisplayName(player)) + amounts(balance, currency) + mapOf(
            "currency" to currency.name,
            "currency_symbol" to currency.symbol
        )

        return fillTokens(raw("balance", currency), values)
    }

    private fun amounts(amount: BigDecimal, currency: Currency): Map<String, String> = mapOf(
        "amount" to currency.display.amounts.decimal(amount),
        "amount_short" to currency.display.amounts.short(amount),
        "amount_formatted" to currency.display.formatted(amount),
        "amount_formatted_short" to currency.display.formattedShort(amount)
    )
}
