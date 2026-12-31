package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.currency.BalanceLimits
import wiki.ecohub.ecobits.api.currency.BalanceStyle
import wiki.ecohub.ecobits.api.currency.CurrencyFormat
import wiki.ecohub.ecobits.api.currency.CurrencySettings
import wiki.ecohub.ecobits.currencies.model.AmountFormat
import wiki.ecohub.ecobits.currencies.model.CurrencyDisplay
import wiki.ecohub.ecobits.currencies.model.CurrencyLimits
import wiki.ecohub.ecobits.currencies.model.CurrencyOptions
import wiki.ecohub.ecobits.currencies.service.Currency
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.text.DecimalFormatSymbols
import java.util.Locale

class CurrencyApiTest {
    private val symbols = DecimalFormatSymbols(Locale.ROOT)
    private val currency = Currency(
        id = "gems",
        display = CurrencyDisplay(
            name = "Gems",
            symbol = "G",
            prefix = null,
            template = "%symbol%%amount%",
            shortTemplate = "%amount%%symbol%",
            amounts = AmountFormat(
                decimalPattern = "0.00",
                shortDecimalPattern = "0.#",
                shortcuts = listOf("", "k"),
                symbols = symbols
            )
        ),
        rules = CurrencyLimits(
            default = "5".toBigDecimal(),
            max = null,
            isDecimal = true,
            maxDecimals = 1
        ),
        options = CurrencyOptions(
            isPayable = true,
            isRegisteredWithVault = false,
            isLocal = true,
            hasShortBalanceCommand = true,
            commands = listOf("gems")
        ),
        key = mockk()
    )

    @Test
    fun `config is readable`() {
        assertEquals("Gems", currency.name)
        assertEquals("G", currency.symbol)
        assertNull(currency.prefix)
        assertEquals(
            BalanceLimits(
                defaultBalance = "5".toBigDecimal(),
                maxBalance = null,
                isDecimal = true,
                maxDecimals = 1
            ),
            currency.limits
        )
        assertEquals(
            CurrencySettings(
                isPayable = true,
                isRegisteredWithVault = false,
                isLocal = true,
                hasBalanceShorthand = true,
                commands = listOf("gems")
            ),
            currency.settings
        )
        assertEquals(
            CurrencyFormat(
                template = "%symbol%%amount%",
                shortTemplate = "%amount%%symbol%",
                decimalPattern = "0.00",
                shortDecimalPattern = "0.#"
            ),
            currency.format
        )
    }

    @Test
    fun `every style is written`() {
        val amount = "1500.25".toBigDecimal()
        val written = BalanceStyle.entries.associateWith { currency.format(amount, it) }

        assertEquals("1500.25", written[BalanceStyle.PLAIN])
        assertEquals("1.5k", written[BalanceStyle.SHORT])
        assertEquals("G1500.25", written[BalanceStyle.FORMATTED])
        assertEquals("1.5kG", written[BalanceStyle.FORMATTED_SHORT])
        assertEquals("1500.25", written[BalanceStyle.RAW])
        assertEquals("1500", written[BalanceStyle.INTEGER])
    }

    @Test
    fun `accepts follows decimals`() {
        assertTrue(currency.accepts("1.5".toBigDecimal()))
        assertFalse(currency.accepts("1.55".toBigDecimal()))
    }
}
