package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.currency.Currency
import wiki.ecohub.ecobits.currencies.integration.EcoBitsSettings
import wiki.ecohub.ecobits.currencies.model.CurrencyOptions
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class CurrencyServiceTest {
    @Test
    fun `currencies keep config order`() {
        val service = currencyService()
        val gems = fakeCurrency("gems")
        val coins = fakeCurrency("coins")

        service.replace(listOf(gems, coins))

        assertEquals(listOf(gems, coins), service.getCurrencies())
        assertSame(coins, service.getCurrency("coins"))
        assertNull(service.getCurrency("tokens"))
    }

    @Test
    fun `replace drops old currencies`() {
        val service = currencyService()
        service.replace(listOf(fakeCurrency("gems")))

        service.replace(listOf(fakeCurrency("coins")))

        assertNull(service.getCurrency("gems"))
    }

    @Test
    fun `later duplicate id wins`() {
        val service = currencyService()
        val second = fakeCurrency("gems")

        service.replace(listOf(fakeCurrency("gems"), second))

        assertSame(second, service.getCurrency("gems"))
        assertEquals(1, service.getCurrencies().size)
    }

    @Test
    fun `vault currency is first one`() {
        val service = currencyService()
        val plain = fakeCurrency("gems")
        val vault = fakeCurrency("coins")
        every { plain.options } returns options(vault = false)
        every { vault.options } returns options(vault = true)

        service.replace(listOf(plain, vault, fakeCurrency("tokens")))

        assertSame(vault, service.getVaultCurrency())
    }

    @Test
    fun `settings are read through`() {
        val settings = mockk<EcoBitsSettings>()
        every { settings.serverId } returns "main"
        every { settings.shortcuts } returns listOf("", "k")
        every { settings.isPayCommandEnabled } returns false
        val service = currencyService(settings)

        assertEquals("main", service.getServerId())
        assertEquals(listOf("", "k"), service.getShortcuts())
        assertFalse(service.isPayCommandEnabled())
    }

    @Test
    fun `resolve finds by id`() {
        val service = currencyService()
        val gems = fakeCurrency("gems")
        service.replace(listOf(gems))
        val outside = mockk<Currency>()
        every { outside.id } returns "gems"
        val unknown = mockk<Currency>()
        every { unknown.id } returns "tokens"

        assertSame(gems, service.resolve(gems))
        assertSame(gems, service.resolve(outside))
        assertThrows<IllegalArgumentException> { service.resolve(unknown) }
    }

    private fun options(vault: Boolean) = CurrencyOptions(
        isPayable = false,
        isRegisteredWithVault = vault,
        isLocal = false,
        hasShortBalanceCommand = false,
        commands = emptyList()
    )
}
