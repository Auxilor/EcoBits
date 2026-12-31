package wiki.ecohub.ecobits.api.leaderboard

import wiki.ecohub.ecobits.api.currency.Currency
import org.bukkit.OfflinePlayer

/** Each currency's balance leaderboard, refreshed on a schedule by eco. */
interface LeaderboardsManager {
    /** `leaderboard.enabled`; while off, every other function returns null. */
    fun isEnabled(): Boolean

    /** [player]'s place on [currency]'s leaderboard, from 1; null when unranked. */
    fun getPosition(player: OfflinePlayer, currency: Currency): Int?

    /** Who holds [position] on [currency]'s leaderboard, from 1; null when nobody does. */
    fun getTop(currency: Currency, position: Int): OfflinePlayer?
}
