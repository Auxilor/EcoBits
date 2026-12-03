package com.willfp.ecobits.api

import com.willfp.ecobits.api.currency.CurrenciesManager
import org.bukkit.Bukkit

interface EcoBitsApi {
    val currencies: CurrenciesManager

    companion object {
        @JvmStatic
        fun get(): EcoBitsApi =
            Bukkit.getServicesManager().load(EcoBitsApi::class.java) ?: error("EcoBits is not enabled")
    }
}
