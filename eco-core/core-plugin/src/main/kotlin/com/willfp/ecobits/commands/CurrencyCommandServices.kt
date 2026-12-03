package com.willfp.ecobits.commands

import com.willfp.ecobits.currencies.integration.EcoBitsSettings
import com.willfp.ecobits.currencies.integration.LeaderboardRegistrar
import com.willfp.ecobits.currencies.service.BalanceService
import com.willfp.ecobits.currencies.service.CurrencyService
import com.willfp.ecobits.currencies.ui.CurrencyMessages

/** The services the currency commands use. */
class CurrencyCommandServices(
    val currencies: CurrencyService,
    val balances: BalanceService,
    val leaderboards: LeaderboardRegistrar,
    val messages: CurrencyMessages,
    val settings: EcoBitsSettings
)
