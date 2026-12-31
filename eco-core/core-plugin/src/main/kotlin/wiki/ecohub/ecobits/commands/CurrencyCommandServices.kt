package wiki.ecohub.ecobits.commands

import wiki.ecohub.ecobits.currencies.integration.EcoBitsSettings
import wiki.ecohub.ecobits.currencies.integration.LeaderboardRegistrar
import wiki.ecohub.ecobits.currencies.service.BalanceService
import wiki.ecohub.ecobits.currencies.service.CurrencyService
import wiki.ecohub.ecobits.currencies.ui.CurrencyMessages

/** The services the currency commands use. */
class CurrencyCommandServices(
    val currencies: CurrencyService,
    val balances: BalanceService,
    val leaderboards: LeaderboardRegistrar,
    val messages: CurrencyMessages,
    val settings: EcoBitsSettings
)
