package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.currency.BalanceLimits
import wiki.ecohub.ecobits.currencies.integration.EcoBitsSettings
import wiki.ecohub.ecobits.currencies.model.CurrencyLimits
import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.ecobits.currencies.service.CurrencyService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.math.BigDecimal
import java.util.UUID

fun fakeCurrency(id: String = "gems", max: BigDecimal? = null, default: BigDecimal = BigDecimal.ZERO): Currency {
    val currency = mockk<Currency>()
    every { currency.id } returns id
    every { currency.limits } returns BalanceLimits(
        defaultBalance = default,
        maxBalance = max,
        isDecimal = true,
        maxDecimals = null
    )
    every { currency.rules } returns CurrencyLimits(
        default = default,
        max = max,
        isDecimal = true,
        maxDecimals = null
    )
    return currency
}

fun fakePlayer(): Player {
    val player = mockk<Player>()
    every { player.uniqueId } returns UUID.randomUUID()
    return player
}

fun fakeOfflinePlayer(): OfflinePlayer {
    val player = mockk<OfflinePlayer>()
    every { player.uniqueId } returns UUID.randomUUID()
    return player
}

fun currencyService(settings: EcoBitsSettings = mockk()): CurrencyService = CurrencyService(settings)
