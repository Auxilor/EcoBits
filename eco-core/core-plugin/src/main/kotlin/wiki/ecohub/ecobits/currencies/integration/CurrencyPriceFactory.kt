package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.entity.Player
import wiki.ecohub.core.price.Price
import wiki.ecohub.core.price.PriceFactory
import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.ui.placeholder.PlaceholderContext
import wiki.ecohub.ui.placeholder.PlaceholderContextSupplier
import java.util.Collections
import java.util.WeakHashMap

/** Lets eco prices be paid in a currency, under its id. */
@LookupKey("<currency>")
class CurrencyPriceFactory(
    private val currency: Currency,
    private val balances: BalancesManager
) : PriceFactory {
    override fun getNames() = listOf(currency.id)

    override fun create(baseContext: PlaceholderContext, function: PlaceholderContextSupplier<Double>): Price =
        CurrencyPrice(baseContext) { function.get(it) }

    private inner class CurrencyPrice(
        private val baseContext: PlaceholderContext,
        private val value: (PlaceholderContext) -> Double
    ) : Price {
        private val multipliers: MutableMap<Player, Double> = Collections.synchronizedMap(WeakHashMap())

        /** Saved in EcoShop sell totals, so a change to it splits the totals already saved. */
        override fun getIdentifier() = "ecobits:${currency.id}"

        override fun canAfford(player: Player, multiplier: Double) =
            balances.getBalance(player, currency).toDouble() >= getValue(player, multiplier)

        override fun pay(player: Player, multiplier: Double) =
            balances.takeBalance(player, currency, getValue(player, multiplier).toBigDecimal())

        override fun giveTo(player: Player, multiplier: Double) =
            balances.giveBalance(player, currency, getValue(player, multiplier).toBigDecimal())

        override fun getValue(player: Player, multiplier: Double) =
            value(baseContext.copyWithPlayer(player)) * getMultiplier(player) * multiplier

        override fun getMultiplier(player: Player) = multipliers[player] ?: 1.0

        override fun setMultiplier(player: Player, multiplier: Double) {
            multipliers[player] = multiplier
        }
    }
}
