package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.currencies.model.AmountFormat
import wiki.ecohub.ecobits.currencies.model.CurrencyDisplay
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.text.DecimalFormatSymbols
import java.util.Locale

class CurrencyDisplayTest {
    private val symbols = DecimalFormatSymbols(Locale.ROOT)
    private val amounts = AmountFormat(
        decimalPattern = "0.00",
        shortDecimalPattern = "0.#",
        shortcuts = listOf("", "k", "M"),
        symbols = symbols
    )
    private val display = CurrencyDisplay(
        name = "Gems",
        symbol = "G",
        prefix = null,
        template = "%symbol%%amount% %currency%",
        shortTemplate = "%amount%%symbol%",
        amounts = amounts
    )

    @Test
    fun `decimal strips trailing zeros`() {
        assertEquals("1.50", amounts.decimal("1.5000".toBigDecimal()))
    }

    @Test
    fun `short uses shortcuts`() {
        assertEquals("1.5k", amounts.short("1500".toBigDecimal()))
        assertEquals("2M", amounts.short("2000000".toBigDecimal()))
        assertEquals("999", amounts.short("999".toBigDecimal()))
        assertEquals("0", amounts.short(BigDecimal.ZERO))
    }

    @Test
    fun `short past shortcuts is plain`() {
        assertEquals("5000000000", amounts.short("5000000000".toBigDecimal()))
    }

    @Test
    fun `templates are filled`() {
        assertEquals("G1.50 Gems", display.formatted("1.5".toBigDecimal()))
        assertEquals("1.5kG", display.formattedShort("1500".toBigDecimal()))
    }
}
