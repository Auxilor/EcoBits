package com.willfp.ecobits.currencies.integration

import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.Currency
import net.milkbowl.vault.economy.Economy
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.core.stdlib.ClassUtils

/** Owns the Vault economy of every currency with `vault: true`. Does nothing without Vault. */
class VaultRegistrar(
    private val plugin: EcoPlugin,
    private val balances: BalanceService
) {
    @Volatile
    var isVaultPresent: Boolean = false
        private set

    private var economies = emptyList<VaultEconomy>()

    /** @return If Vault is installed. */
    fun detect(): Boolean {
        isVaultPresent = ClassUtils.exists("net.milkbowl.vault.economy.Economy")
        return isVaultPresent
    }

    fun update(currencies: List<Currency>) {
        if (!isVaultPresent) {
            return
        }

        val services = plugin.server.servicesManager

        economies.forEach { services.unregister(Economy::class.java, it) }
        economies = currencies.filter { it.options.isRegisteredWithVault }.map { VaultEconomy(it, balances) }
        economies.forEach { services.register(Economy::class.java, it, plugin, ServicePriority.Highest) }
    }
}
