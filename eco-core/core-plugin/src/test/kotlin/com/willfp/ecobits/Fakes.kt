package com.willfp.ecobits

import com.willfp.ecobits.currencies.model.CurrencyLimits
import com.willfp.ecobits.currencies.service.Currency
import io.mockk.every
import io.mockk.mockk
import org.bukkit.OfflinePlayer
import java.math.BigDecimal
import java.util.UUID

fun fakeCurrency(id: String = "gems", max: BigDecimal? = null): Currency {
    val currency = mockk<Currency>()
    every { currency.id } returns id
    every { currency.limits } returns CurrencyLimits(
        default = BigDecimal.ZERO,
        max = max,
        isDecimal = true,
        maxDecimals = null
    )
    return currency
}

fun fakePlayer(): OfflinePlayer {
    val player = mockk<OfflinePlayer>()
    every { player.uniqueId } returns UUID.randomUUID()
    return player
}
