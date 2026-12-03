package com.willfp.ecobits

import com.willfp.ecobits.api.EcoBitsApi
import com.willfp.ecobits.commands.CurrencyCommandRegistrar
import com.willfp.ecobits.commands.CurrencyCommandServices
import com.willfp.ecobits.commands.ecoBitsCommand
import com.willfp.ecobits.core.api.EcoBitsServices
import com.willfp.ecobits.core.persistence.BalanceKeys
import com.willfp.ecobits.core.placeholders.PlaceholderRegistrar
import com.willfp.ecobits.currencies.integration.CurrencyLoader
import com.willfp.ecobits.currencies.integration.CurrencyPlaceholders
import com.willfp.ecobits.currencies.integration.EcoBitsSettings
import com.willfp.ecobits.currencies.integration.LeaderboardRegistrar
import com.willfp.ecobits.currencies.integration.PriceFactoryRegistrar
import com.willfp.ecobits.currencies.integration.TopPlaceholder
import com.willfp.ecobits.currencies.integration.VaultRegistrar
import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.CurrencyBalanceEvents
import com.willfp.ecobits.currencies.service.CurrencyService
import com.willfp.ecobits.currencies.service.EcoSavedPlayers
import com.willfp.ecobits.currencies.service.LeaderboardService
import com.willfp.ecobits.currencies.service.ProfileBalanceStore
import com.willfp.ecobits.currencies.ui.CurrencyMessages
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.core.Eco
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.provider.metrics.EcoMetricsChart

/** Composition root: wiring only. */
class EcoBitsPlugin : EcoPlugin() {
    private val settings = EcoBitsSettings(this)
    private val placeholderRegistrar = PlaceholderRegistrar(this)
    private val loader = CurrencyLoader(BalanceKeys(this, settings.serverId), settings)

    private val currencies = CurrencyService(settings)
    private val balances = BalanceService(
        ProfileBalanceStore(),
        CurrencyBalanceEvents(this),
        EcoSavedPlayers(this),
        currencies::resolve
    )

    private val leaderboards = LeaderboardRegistrar(this, settings)
    private val prices = PriceFactoryRegistrar(balances)
    private val vault = VaultRegistrar(this, balances)

    private val commandServices = CurrencyCommandServices(
        currencies,
        balances,
        leaderboards,
        CurrencyMessages(this),
        settings
    )
    private val currencyCommands = CurrencyCommandRegistrar(this, commandServices)

    private val placeholders = CurrencyPlaceholders(
        currencies,
        balances,
        TopPlaceholder(this, currencies, balances, leaderboards, settings)
    )

    private val api = EcoBitsServices(
        currencies = currencies,
        balances = balances,
        leaderboards = LeaderboardService(leaderboards, settings, currencies::resolve)
    )

    override fun handleLoad() {
        if (vault.detect()) {
            loadCurrencies()
        }
    }

    override fun handleEnable() {
        server.servicesManager.register(EcoBitsApi::class.java, api, this, ServicePriority.Normal)
    }

    override fun handleReload() {
        loadCurrencies()
        leaderboards.register(currencies.getCurrencies())
    }

    override fun loadPluginCommands(): List<EcoCommand> = listOf(ecoBitsCommand(commandServices))

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_currencies") { currencies.getCurrencies().size },
        EcoMetricsChart.SingleLine("vault_currencies") {
            currencies.getCurrencies().count { it.options.isRegisteredWithVault }
        },
        EcoMetricsChart.SingleLine("payable_currencies") { currencies.getCurrencies().count { it.options.isPayable } },
        EcoMetricsChart.SimplePie("leaderboard_enabled") {
            if (settings.isLeaderboardEnabled) "enabled" else "disabled"
        },
        EcoMetricsChart.SimplePie("vault_present") {
            if (vault.isVaultPresent) "present" else "absent"
        }
    )

    private fun loadCurrencies() {
        Eco.get().beginCommandBatch()
        try {
            currencies.replace(loader.loadAll(configYml))
            prices.update(currencies.getCurrencies())
            vault.update(currencies.getCurrencies())
            currencyCommands.update(currencies.getCurrencies())
            placeholderRegistrar.registerAll(listOf(placeholders))
        } finally {
            Eco.get().endCommandBatch()
        }
    }
}
