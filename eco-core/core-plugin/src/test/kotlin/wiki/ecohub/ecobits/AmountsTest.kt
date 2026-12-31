package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.currencies.model.formatWithExtension
import wiki.ecohub.ecobits.currencies.model.hasDecimals
import wiki.ecohub.ecobits.currencies.model.numOfDecimals
import wiki.ecohub.ecobits.currencies.model.withoutDoubleTail
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Locale

class AmountsTest {
    @Test
    fun `decimals are counted`() {
        assertTrue("1.5".toBigDecimal().hasDecimals())
        assertFalse("1.00".toBigDecimal().hasDecimals())
        assertEquals(0, "1.00".toBigDecimal().numOfDecimals())
        assertEquals(3, "1.125".toBigDecimal().numOfDecimals())
    }

    @Test
    fun `double tail is rounded off`() {
        val tail = "0.1000000000000000055511151231257827021181583404541015625".toBigDecimal()

        assertEquals(12, tail.withoutDoubleTail().scale())
        assertEquals("0.1".toBigDecimal(), "0.1".toBigDecimal().withoutDoubleTail())
    }

    @Test
    fun `vault format uses suffixes`() {
        val locale = Locale.getDefault()
        Locale.setDefault(Locale.ROOT)
        try {
            assertEquals("1.5k", "1500".toBigDecimal().formatWithExtension())
            assertEquals("2.0M", "2000000".toBigDecimal().formatWithExtension())
            assertEquals("999", "999".toBigDecimal().formatWithExtension())
        } finally {
            Locale.setDefault(locale)
        }
    }
}
