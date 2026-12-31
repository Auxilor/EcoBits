package wiki.ecohub.ecobits.core.persistence

import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import java.math.BigDecimal

/** The data key each currency's balances are saved under. */
class BalanceKeys(
    private val plugin: EcoPlugin,
    private val serverId: String
) {
    /** A local currency's key carries the server id, so it is not synced between servers. */
    fun balance(id: String, isLocal: Boolean, default: BigDecimal): PersistentDataKey<BigDecimal> =
        PersistentDataKey(
            plugin.createNamespacedKey(if (isLocal) "${serverId}_$id" else id),
            PersistentDataKeyType.BIG_DECIMAL,
            default
        )
}
