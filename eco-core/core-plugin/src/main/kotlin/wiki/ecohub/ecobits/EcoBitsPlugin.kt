package wiki.ecohub.ecobits

import wiki.ecohub.ecobits.api.EcoBitsApi
import wiki.ecohub.ecobits.commands.CurrencyCommandRegistrar
import wiki.ecohub.ecobits.commands.CurrencyCommandServices
import wiki.ecohub.ecobits.commands.ecoBitsCommand
import wiki.ecohub.ecobits.core.api.EcoBitsServices
import wiki.ecohub.ecobits.core.persistence.BalanceKeys
import wiki.ecohub.ecobits.core.placeholders.PlaceholderRegistrar
import wiki.ecohub.ecobits.currencies.integration.CurrencyLoader
import wiki.ecohub.ecobits.currencies.integration.CurrencyPlaceholders
import wiki.ecohub.ecobits.currencies.integration.EcoBitsSettings
import wiki.ecohub.ecobits.currencies.integration.LeaderboardRegistrar
import wiki.ecohub.ecobits.currencies.integration.PriceFactoryRegistrar
import wiki.ecohub.ecobits.currencies.integration.TopPlaceholder
import wiki.ecohub.ecobits.currencies.integration.VaultRegistrar
import wiki.ecohub.ecobits.currencies.service.BalanceService
import wiki.ecohub.ecobits.currencies.service.CurrencyBalanceEvents
import wiki.ecohub.ecobits.currencies.service.Currency
import wiki.ecohub.ecobits.currencies.service.CurrencyService
import wiki.ecohub.ecobits.currencies.service.EcoSavedPlayers
import wiki.ecohub.ecobits.currencies.service.LeaderboardService
import wiki.ecohub.ecobits.currencies.service.ProfileBalanceStore
import wiki.ecohub.ecobits.currencies.ui.CurrencyMessages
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
        TopPlaceholder(this, currencies, balances, leaderboards, settings),
        settings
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
        currencyCommands.allowByDefault(loadCurrencies())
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

    private fun loadCurrencies(): List<Currency> {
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

        return currencies.getCurrencies()
    }
}
