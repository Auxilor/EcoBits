package com.willfp.ecobits

import com.willfp.ecobits.currencies.model.CurrencyLimits
import com.willfp.ecobits.currencies.model.PaymentResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal

class CurrencyLimitsTest {
    private val capped = CurrencyLimits(
        default = BigDecimal.ZERO,
        max = "100".toBigDecimal(),
        isDecimal = true,
        maxDecimals = 2
    )
    private val whole = CurrencyLimits(default = BigDecimal.ZERO, max = null, isDecimal = false, maxDecimals = null)

    @Test
    fun `whole currency takes integers`() {
        assertTrue(whole.accepts("5".toBigDecimal()))
        assertTrue(whole.accepts("5.00".toBigDecimal()))
        assertFalse(whole.accepts("5.5".toBigDecimal()))
    }

    @Test
    fun `decimal places are limited`() {
        assertTrue(capped.accepts("1.25".toBigDecimal()))
        assertFalse(capped.accepts("1.255".toBigDecimal()))
        assertTrue(capped.copy(maxDecimals = null).accepts("1.255".toBigDecimal()))
    }

    @Test
    fun `balance clamps to bounds`() {
        assertEquals(BigDecimal.ZERO, capped.coerce("-3".toBigDecimal()))
        assertEquals("100".toBigDecimal(), capped.coerce("150".toBigDecimal()))
        assertEquals("150".toBigDecimal(), whole.coerce("150".toBigDecimal()))
    }

    @Test
    fun `payment checks sender first`() {
        assertEquals(
            PaymentResult.CANNOT_AFFORD,
            capped.payment(
                senderBalance = "5".toBigDecimal(),
                recipientBalance = "200".toBigDecimal(),
                amount = "10".toBigDecimal()
            )
        )
        assertEquals(
            PaymentResult.OVER_MAX,
            capped.payment(
                senderBalance = "50".toBigDecimal(),
                recipientBalance = "101".toBigDecimal(),
                amount = "10".toBigDecimal()
            )
        )
        assertEquals(
            PaymentResult.PAID,
            capped.payment(
                senderBalance = "50".toBigDecimal(),
                recipientBalance = "100".toBigDecimal(),
                amount = "10".toBigDecimal()
            )
        )
    }

    @Test
    fun `no max fits anything`() {
        assertTrue(whole.fits("1E30".toBigDecimal()))
        assertFalse(capped.fits("100.01".toBigDecimal()))
    }
}
