package wiki.ecohub.ecobits.api

import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.api.currency.CurrenciesManager
import wiki.ecohub.ecobits.api.leaderboard.LeaderboardsManager
import org.bukkit.Bukkit

/** EcoBits' public API, registered with Bukkit's services manager while EcoBits is enabled. */
interface EcoBitsApi {
    /** Every currency, and the plugin-wide settings in `config.yml`. */
    val currencies: CurrenciesManager

    /** Each player's balances, and changing them as the commands, Vault and prices do. */
    val balances: BalancesManager

    /** Each currency's balance leaderboard. */
    val leaderboards: LeaderboardsManager

    /** Lookup of the registered API. */
    companion object {
        /**
         * Gets the API registered by EcoBits.
         *
         * @return The API.
         * @throws IllegalStateException If EcoBits is not enabled.
         */
        @JvmStatic
        fun get(): EcoBitsApi =
            Bukkit.getServicesManager().load(EcoBitsApi::class.java) ?: error("EcoBits is not enabled")
    }
}
