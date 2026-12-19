package wiki.ecohub.ecobits.currencies.service

import wiki.ecohub.ecobits.currencies.model.withoutDoubleTail
import org.bukkit.OfflinePlayer
import wiki.ecohub.game.entity.player.profile
import java.math.BigDecimal

/** Reads and writes saved balances. */
interface BalanceStore {
    fun read(player: OfflinePlayer, currency: Currency): BigDecimal

    fun write(player: OfflinePlayer, currency: Currency, balance: BigDecimal)
}

/** Balances in each player's eco profile. */
class ProfileBalanceStore : BalanceStore {
    override fun read(player: OfflinePlayer, currency: Currency): BigDecimal =
        player.profile.read(currency.key).withoutDoubleTail()

    override fun write(player: OfflinePlayer, currency: Currency, balance: BigDecimal) {
        player.profile.write(currency.key, balance)
    }
}
