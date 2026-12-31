package wiki.ecohub.ecobits

import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.ecobits.currencies.integration.CurrencyPriceFactory

class CurrencyPriceFactoryTest {
    @Test
    fun `identifier per currency`() {
        assertEquals("ecobits:gems", identifierOf("gems"))
        assertEquals("ecobits:crystals", identifierOf("crystals"))
    }

    private fun identifierOf(id: String) =
        CurrencyPriceFactory(fakeCurrency(id), mockk()).create(mockk()) { 1.0 }.getIdentifier()
}
