package com.willfp.ecobits.api.event

import com.willfp.ecobits.api.currency.Currency
import org.bukkit.OfflinePlayer

/** Implemented by every EcoBits event. */
interface CurrencyEvent {
    /** The player whose balance is involved. */
    val player: OfflinePlayer

    /** The currency. */
    val currency: Currency
}
