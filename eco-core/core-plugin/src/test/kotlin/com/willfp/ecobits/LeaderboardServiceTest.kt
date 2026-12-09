package com.willfp.ecobits

import com.willfp.ecobits.core.api.EcoBitsServices
import com.willfp.ecobits.currencies.integration.EcoBitsSettings
import com.willfp.ecobits.currencies.integration.LeaderboardRegistrar
import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.LeaderboardService
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.modules.leaderboards.leaderboard.Leaderboard

class LeaderboardServiceTest {
    private val currency = fakeCurrency()
    private val registrar = mockk<LeaderboardRegistrar>()
    private val settings = mockk<EcoBitsSettings>()
    private val service = LeaderboardService(registrar, settings) { currency }

    @Test
    fun `positions come from eco`() {
        val player = fakeOfflinePlayer()
        val leaderboard = mockk<Leaderboard>()
        every { registrar.find(currency) } returns leaderboard
        every { leaderboard.getPosition(player.uniqueId) } returns 3
        every { leaderboard.getTop(1)?.player } returns player
        every { settings.isLeaderboardEnabled } returns true

        assertTrue(service.isEnabled())
        assertEquals(3, service.getPosition(player, currency))
        assertSame(player, service.getTop(currency, 1))
    }

    @Test
    fun `nothing while disabled`() {
        every { registrar.find(currency) } returns null

        assertNull(service.getPosition(fakeOfflinePlayer(), currency))
        assertNull(service.getTop(currency, 1))
    }

    @Test
    fun `api exposes every manager`() {
        val currencies = currencyService()
        val balances = mockk<BalanceService>()
        val api = EcoBitsServices(currencies, balances, service)

        assertSame(currencies, api.currencies)
        assertSame(balances, api.balances)
        assertSame(service, api.leaderboards)
    }
}
