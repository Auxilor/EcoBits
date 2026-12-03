package com.willfp.ecobits

import com.willfp.ecobits.currencies.model.PaymentResult
import com.willfp.ecobits.currencies.service.BalanceService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.util.concurrent.CopyOnWriteArrayList

class BalanceServiceTest {
    private val gains = CopyOnWriteArrayList<Pair<BigDecimal, BigDecimal>>()
    private val service = BalanceService(FakeBalanceStore()) { _, _, amount, balance -> gains += amount to balance }
    private val currency = fakeCurrency(max = "100".toBigDecimal())
    private val player = fakePlayer()

    @Test
    fun `set and adjust clamp`() {
        service.setBalance(player, currency, "40".toBigDecimal())
        service.adjustBalance(player, currency, "-50".toBigDecimal())
        assertEquals(BigDecimal.ZERO, service.getBalance(player, currency))

        service.adjustBalance(player, currency, "500".toBigDecimal())
        assertEquals("100".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `gain reported only on rise`() {
        service.setBalance(player, currency, "40".toBigDecimal())
        service.adjustBalance(player, currency, "-10".toBigDecimal())
        service.adjustBalance(player, currency, "80".toBigDecimal())

        assertEquals(
            listOf("40".toBigDecimal() to "40".toBigDecimal(), "70".toBigDecimal() to "100".toBigDecimal()),
            gains
        )
    }

    @Test
    fun `null change leaves balance`() {
        service.setBalance(player, currency, "5".toBigDecimal())

        assertFalse(service.changeBalance(player, currency) { null })
        assertTrue(service.changeBalance(player, currency) { it + BigDecimal.ONE })
        assertEquals("6".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `pay moves the amount`() {
        val recipient = fakePlayer()
        service.setBalance(player, currency, "30".toBigDecimal())
        gains.clear()

        assertEquals(PaymentResult.PAID, service.pay(player, recipient, currency, "10".toBigDecimal()))

        assertEquals("20".toBigDecimal(), service.getBalance(player, currency))
        assertEquals("10".toBigDecimal(), service.getBalance(recipient, currency))
        assertEquals(listOf("10".toBigDecimal() to "10".toBigDecimal()), gains)
    }

    @Test
    fun `refused pay changes nothing`() {
        val recipient = fakePlayer()
        service.setBalance(player, currency, "30".toBigDecimal())
        service.setBalance(recipient, currency, "95".toBigDecimal())

        assertEquals(PaymentResult.CANNOT_AFFORD, service.pay(player, recipient, currency, "31".toBigDecimal()))
        assertEquals(PaymentResult.OVER_MAX, service.pay(player, recipient, currency, "10".toBigDecimal()))
        assertEquals("30".toBigDecimal(), service.getBalance(player, currency))
        assertEquals("95".toBigDecimal(), service.getBalance(recipient, currency))
    }
}
