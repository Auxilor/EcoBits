package com.willfp.ecobits.currencies.integration

import com.willfp.ecobits.currencies.model.formatWithExtension
import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.Currency
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.economy.VaultEconomyAdapter
import java.math.BigDecimal

/** A currency as a Vault economy. Taking more than the balance, or giving past the maximum, is refused. */
class VaultEconomy(
    private val currency: Currency,
    private val balances: BalanceService
) : VaultEconomyAdapter("EcoBits ${currency.id}") {
    override val currencyName: String
        get() = currency.name

    override fun formatAmount(amount: BigDecimal): String = amount.formatWithExtension()

    override fun balance(player: OfflinePlayer): BigDecimal = balances.getBalance(player, currency)

    override fun take(player: OfflinePlayer, amount: BigDecimal): Boolean =
        balances.changeBalance(player, currency) { balance -> if (balance < amount) null else balance - amount }

    override fun give(player: OfflinePlayer, amount: BigDecimal): Boolean =
        balances.changeBalance(player, currency) { balance -> (balance + amount).takeIf { currency.limits.fits(it) } }
}
