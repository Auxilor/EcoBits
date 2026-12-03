package com.willfp.ecobits

import com.willfp.ecobits.currencies.service.BalanceStore
import com.willfp.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import java.math.BigDecimal
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Balances held in memory. */
class FakeBalanceStore : BalanceStore {
    private val balances = ConcurrentHashMap<Pair<UUID, String>, BigDecimal>()

    override fun read(player: OfflinePlayer, currency: Currency): BigDecimal =
        balances[player.uniqueId to currency.id] ?: currency.limits.default

    override fun write(player: OfflinePlayer, currency: Currency, balance: BigDecimal) {
        balances[player.uniqueId to currency.id] = balance
    }
}
