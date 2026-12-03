package com.willfp.ecobits.api.event

import com.willfp.ecobits.api.currency.Currency
import org.bukkit.OfflinePlayer

/** Implemented by every EcoBits event. */
interface CurrencyEvent {
    val player: OfflinePlayer

    val currency: Currency
}
