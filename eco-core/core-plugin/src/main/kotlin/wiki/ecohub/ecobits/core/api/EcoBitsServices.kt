package wiki.ecohub.ecobits.core.api

import wiki.ecohub.ecobits.api.EcoBitsApi
import wiki.ecohub.ecobits.api.balance.BalancesManager
import wiki.ecohub.ecobits.api.currency.CurrenciesManager
import wiki.ecohub.ecobits.api.leaderboard.LeaderboardsManager

/** The API, as registered with the services manager. */
class EcoBitsServices(
    override val currencies: CurrenciesManager,
    override val balances: BalancesManager,
    override val leaderboards: LeaderboardsManager
) : EcoBitsApi
