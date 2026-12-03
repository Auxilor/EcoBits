package com.willfp.ecobits.api

import com.willfp.ecobits.api.balance.BalancesManager
import com.willfp.ecobits.api.currency.CurrenciesManager
import com.willfp.ecobits.api.leaderboard.LeaderboardsManager
import org.bukkit.Bukkit

interface EcoBitsApi {
    /** Every currency, and the plugin-wide settings in `config.yml`. */
    val currencies: CurrenciesManager

    /** Each player's balances, and changing them as the commands, Vault and prices do. */
    val balances: BalancesManager

    /** Each currency's balance leaderboard. */
    val leaderboards: LeaderboardsManager

    companion object {
        @JvmStatic
        fun get(): EcoBitsApi =
            Bukkit.getServicesManager().load(EcoBitsApi::class.java) ?: error("EcoBits is not enabled")
    }
}
