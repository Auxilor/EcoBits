package com.willfp.ecobits.core.api

import com.willfp.ecobits.api.EcoBitsApi
import com.willfp.ecobits.api.balance.BalancesManager
import com.willfp.ecobits.api.currency.CurrenciesManager
import com.willfp.ecobits.api.leaderboard.LeaderboardsManager

/** The API, as registered with the services manager. */
class EcoBitsServices(
    override val currencies: CurrenciesManager,
    override val balances: BalancesManager,
    override val leaderboards: LeaderboardsManager
) : EcoBitsApi
