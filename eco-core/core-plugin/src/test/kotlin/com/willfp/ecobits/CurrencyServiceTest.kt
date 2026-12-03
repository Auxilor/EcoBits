package com.willfp.ecobits

import com.willfp.ecobits.currencies.service.CurrencyService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CurrencyServiceTest {
    @Test
    fun `currencies keep config order`() {
        val service = CurrencyService()
        val gems = fakeCurrency("gems")
        val coins = fakeCurrency("coins")

        service.replace(listOf(gems, coins))

        assertEquals(listOf(gems, coins), service.getCurrencies())
        assertSame(coins, service.getCurrency("coins"))
        assertNull(service.getCurrency("tokens"))
    }

    @Test
    fun `replace drops old currencies`() {
        val service = CurrencyService()
        service.replace(listOf(fakeCurrency("gems")))

        service.replace(listOf(fakeCurrency("coins")))

        assertNull(service.getCurrency("gems"))
    }

    @Test
    fun `later duplicate id wins`() {
        val service = CurrencyService()
        val second = fakeCurrency("gems")

        service.replace(listOf(fakeCurrency("gems"), second))

        assertSame(second, service.getCurrency("gems"))
        assertEquals(1, service.getCurrencies().size)
    }
}
