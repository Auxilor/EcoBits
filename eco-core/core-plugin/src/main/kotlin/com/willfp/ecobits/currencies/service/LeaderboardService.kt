package com.willfp.ecobits.currencies.service

import com.willfp.ecobits.api.currency.Currency as CurrencyApi
import com.willfp.ecobits.api.leaderboard.LeaderboardsManager
import com.willfp.ecobits.currencies.integration.EcoBitsSettings
import com.willfp.ecobits.currencies.integration.LeaderboardRegistrar
import org.bukkit.OfflinePlayer

class LeaderboardService(
    private val leaderboards: LeaderboardRegistrar,
    private val settings: EcoBitsSettings,
    private val resolve: (CurrencyApi) -> Currency
) : LeaderboardsManager {
    override fun isEnabled(): Boolean = settings.isLeaderboardEnabled

    override fun getPosition(player: OfflinePlayer, currency: CurrencyApi): Int? =
        leaderboards.find(resolve(currency))?.getPosition(player.uniqueId)

    override fun getTop(currency: CurrencyApi, position: Int): OfflinePlayer? =
        leaderboards.find(resolve(currency))?.getTop(position)?.player
}
