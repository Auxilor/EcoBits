package com.willfp.ecobits.core.api

import com.willfp.ecobits.api.EcoBitsApi
import com.willfp.ecobits.api.currency.CurrenciesManager

/** The API, as registered with the services manager. */
class EcoBitsServices(
    override val currencies: CurrenciesManager
) : EcoBitsApi
