package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.event.CurrencyGainEvent
import wiki.ecohub.ecobits.api.event.CurrencyLoseEvent
import wiki.ecohub.ecobits.api.event.CurrencyPayEvent
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.bukkit.Bukkit
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test

class CurrencyEventsTest {
    private val currency = fakeCurrency()

    @BeforeEach
    fun mainThread() {
        mockkStatic(Bukkit::class)
        every { Bukkit.getServer() } returns mockk { every { isPrimaryThread } returns true }
    }

    @AfterEach
    fun release() {
        unmockkStatic(Bukkit::class)
    }

    @Test
    fun `gain and lose carry amounts`() {
        val player = fakeOfflinePlayer()
        val gain = CurrencyGainEvent(
            player = player,
            currency = currency,
            amountGained = "5".toBigDecimal(),
            newBalance = "15".toBigDecimal(),
            isAsync = false
        )
        val lose = CurrencyLoseEvent(
            player = player,
            currency = currency,
            amountLost = "3".toBigDecimal(),
            newBalance = "12".toBigDecimal(),
            isAsync = false
        )

        assertSame(player, gain.player)
        assertSame(currency, gain.currency)
        assertEquals("5".toBigDecimal(), gain.amountGained)
        assertEquals("15".toBigDecimal(), gain.newBalance)
        assertEquals("3".toBigDecimal(), lose.amountLost)
        assertEquals("12".toBigDecimal(), lose.newBalance)
        assertSame(CurrencyGainEvent.getHandlerList(), gain.handlers)
        assertSame(CurrencyLoseEvent.getHandlerList(), lose.handlers)
        assertFalse(gain.isAsynchronous)
    }

    @Test
    fun `pay event can be cancelled`() {
        val payer = fakePlayer()
        val recipient = fakeOfflinePlayer()
        val event = CurrencyPayEvent(payer, recipient, currency, "10".toBigDecimal(), isAsync = false)

        assertFalse(event.isCancelled)
        event.isCancelled = true

        assertTrue(event.isCancelled)
        assertSame(payer, event.player)
        assertSame(recipient, event.recipient)
        assertEquals("10".toBigDecimal(), event.amount)
        assertSame(CurrencyPayEvent.getHandlerList(), event.handlers)
    }
}
