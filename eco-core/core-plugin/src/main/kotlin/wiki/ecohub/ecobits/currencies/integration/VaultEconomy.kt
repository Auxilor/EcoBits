package wiki.ecohub.ecobits.currencies.integration

import wiki.ecohub.ecobits.currencies.model.formatWithExtension
import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.economy.vault.VaultEconomyAdapter
import java.math.BigDecimal

/** A currency as a Vault economy. Taking more than the balance, or giving past the maximum, is refused. */
class VaultEconomy(
    private val currency: Currency,
    private val balances: BalancesManager
) : VaultEconomyAdapter("EcoBits ${currency.id}") {
    override val currencyName: String
        get() = currency.name

    override fun formatAmount(amount: BigDecimal): String = amount.formatWithExtension()

    override fun balance(player: OfflinePlayer): BigDecimal = balances.getBalance(player, currency)

    override fun take(player: OfflinePlayer, amount: BigDecimal): Boolean =
        balances.withdraw(player, currency, amount)

    override fun give(player: OfflinePlayer, amount: BigDecimal): Boolean =
        balances.deposit(player, currency, amount)
}
