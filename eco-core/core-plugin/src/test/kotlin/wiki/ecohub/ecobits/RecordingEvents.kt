package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.currencies.service.BalanceEvents
import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import java.math.BigDecimal
import java.util.concurrent.CopyOnWriteArrayList

/** Records every balance event, as `gain 5 -> 10`. */
class RecordingEvents(private val allowPayments: Boolean = true) : BalanceEvents {
    val seen = CopyOnWriteArrayList<String>()

    override fun paying(payer: Player, recipient: OfflinePlayer, currency: Currency, amount: BigDecimal): Boolean {
        seen += "pay $amount"
        return allowPayments
    }

    override fun gained(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal) {
        seen += "gain $amount -> $newBalance"
    }

    override fun lost(player: OfflinePlayer, currency: Currency, amount: BigDecimal, newBalance: BigDecimal) {
        seen += "lose $amount -> $newBalance"
    }
}
