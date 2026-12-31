package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.balance.PaymentResult
import wiki.ecohub.ecobits.currencies.service.BalanceService
import wiki.ecohub.ecobits.currencies.service.SavedPlayers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BalanceServiceTest {
    private val events = RecordingEvents()
    private val currency = fakeCurrency(max = "100".toBigDecimal(), default = "5".toBigDecimal())
    private val player = fakePlayer()
    private val others = listOf(fakeOfflinePlayer(), fakeOfflinePlayer())
    private val savedPlayers = SavedPlayers { _, then, action ->
        (others + player).forEach(action)
        then()
    }
    private val service = BalanceService(FakeBalanceStore(), events, savedPlayers) { currency }

    @Test
    fun `give and take clamp`() {
        service.setBalance(player, currency, "40".toBigDecimal())
        service.takeBalance(player, currency, "50".toBigDecimal())
        assertEquals("0".toBigDecimal(), service.getBalance(player, currency))

        service.giveBalance(player, currency, "500".toBigDecimal())
        assertEquals("100".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `changes fire gain and lose`() {
        service.setBalance(player, currency, "40".toBigDecimal())
        service.takeBalance(player, currency, "10".toBigDecimal())
        service.giveBalance(player, currency, "80".toBigDecimal())
        service.setBalance(player, currency, "100".toBigDecimal())

        assertEquals(listOf("gain 35 -> 40", "lose 10 -> 30", "gain 70 -> 100"), events.seen)
    }

    @Test
    fun `reset goes to default`() {
        service.setBalance(player, currency, "40".toBigDecimal())

        service.resetBalance(player, currency)

        assertEquals("5".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `reset all covers everyone`() {
        (others + player).forEach { service.setBalance(it, currency, "60".toBigDecimal()) }
        var done = false

        service.resetAllBalances(currency) { done = true }

        assertTrue(done)
        (others + player).forEach { assertEquals("5".toBigDecimal(), service.getBalance(it, currency)) }
    }

    @Test
    fun `deposit refused past max`() {
        service.setBalance(player, currency, "95".toBigDecimal())

        assertFalse(service.deposit(player, currency, "10".toBigDecimal()))
        assertTrue(service.deposit(player, currency, "5".toBigDecimal()))
        assertEquals("100".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `withdraw refused when short`() {
        service.setBalance(player, currency, "10".toBigDecimal())

        assertFalse(service.withdraw(player, currency, "11".toBigDecimal()))
        assertTrue(service.withdraw(player, currency, "4".toBigDecimal()))
        assertEquals("6".toBigDecimal(), service.getBalance(player, currency))
    }

    @Test
    fun `pay moves the amount`() {
        val recipient = others.first()
        service.setBalance(player, currency, "30".toBigDecimal())
        events.seen.clear()

        assertEquals(PaymentResult.PAID, service.pay(player, recipient, currency, "10".toBigDecimal()))

        assertEquals("20".toBigDecimal(), service.getBalance(player, currency))
        assertEquals("15".toBigDecimal(), service.getBalance(recipient, currency))
        assertEquals(listOf("pay 10", "lose 10 -> 20", "gain 10 -> 15"), events.seen)
    }

    @Test
    fun `refused pay changes nothing`() {
        val recipient = others.first()
        service.setBalance(player, currency, "30".toBigDecimal())
        service.setBalance(recipient, currency, "95".toBigDecimal())

        assertEquals(PaymentResult.CANNOT_AFFORD, service.pay(player, recipient, currency, "31".toBigDecimal()))
        assertEquals(PaymentResult.OVER_MAX, service.pay(player, recipient, currency, "10".toBigDecimal()))
        assertEquals("30".toBigDecimal(), service.getBalance(player, currency))
        assertEquals("95".toBigDecimal(), service.getBalance(recipient, currency))
    }

    @Test
    fun `cancelled pay changes nothing`() {
        val cancelling = BalanceService(FakeBalanceStore(), RecordingEvents(allowPayments = false), savedPlayers) {
            currency
        }
        cancelling.setBalance(player, currency, "30".toBigDecimal())

        val result = cancelling.pay(
            payer = player,
            recipient = others.first(),
            currency = currency,
            amount = "10".toBigDecimal()
        )

        assertEquals(PaymentResult.CANCELLED, result)
        assertEquals("30".toBigDecimal(), cancelling.getBalance(player, currency))
    }
}
