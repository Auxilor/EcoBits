package com.willfp.ecobits.integrations

import com.willfp.ecobits.currencies.Currency
import com.willfp.ecobits.currencies.changeBalance
import com.willfp.ecobits.currencies.formatWithExtension
import com.willfp.ecobits.currencies.getBalance
import org.bukkit.OfflinePlayer
import wiki.ecohub.modules.economy.VaultEconomyAdapter
import java.math.BigDecimal

class IntegrationVault(
    private val currency: Currency
) : VaultEconomyAdapter("EcoBits ${currency.id}") {
    override val currencyName: String
        get() = currency.name

    override fun formatAmount(amount: BigDecimal): String = amount.formatWithExtension()

    override fun balance(player: OfflinePlayer): BigDecimal = player.getBalance(currency)

    override fun take(player: OfflinePlayer, amount: BigDecimal): Boolean =
        player.changeBalance(currency) { balance -> if (balance < amount) null else balance - amount }

    override fun give(player: OfflinePlayer, amount: BigDecimal): Boolean =
        player.changeBalance(currency) { balance ->
            val newBalance = balance + amount
            if (currency.max != null && newBalance > currency.max) null else newBalance
        }

    companion object {
        var isVaultPresent: Boolean = false
            internal set
    }
}
