package net.auroracraft.lib.api

import net.auroracraft.lib.api.currency.AuroraCurrency

/**
 * Static access to the [AuroraLibApi] service.
 *
 * ```kotlin
 * val lib = AuroraLibProvider.get()
 * val money = lib.defaultCurrency() ?: return
 * ```
 * ```java
 * AuroraLibApi lib = AuroraLibProvider.get();
 * AuroraCurrency money = lib.defaultCurrency();
 * ```
 *
 * The service is registered while the AuroraLib plugin is enabled. Plugins
 * using it should declare `depend: [AuroraLib]` (or `softdepend` and check
 * [isAvailable]).
 */
object AuroraLibProvider {

    @Volatile
    private var instance: AuroraLibApi? = null

    /** The AuroraLib service. Throws [IllegalStateException] if AuroraLib is not enabled. */
    @JvmStatic
    fun get(): AuroraLibApi =
        instance ?: throw IllegalStateException(
            "AuroraLib is not enabled — add 'depend: [AuroraLib]' to your plugin.yml"
        )

    /** The AuroraLib service, or null if AuroraLib is not enabled. */
    @JvmStatic
    fun getOrNull(): AuroraLibApi? = instance

    @JvmStatic
    fun isAvailable(): Boolean = instance != null

    // ---- convenience shortcuts ------------------------------------------------

    /** Shortcut for `get().defaultCurrency()`; null when unavailable/empty. */
    @JvmStatic
    fun defaultCurrency(): AuroraCurrency? = instance?.defaultCurrency()

    /** Shortcut for `get().currency(id)`; null when unavailable/unknown. */
    @JvmStatic
    fun currency(id: String): AuroraCurrency? = instance?.currency(id)

    /** Internal — called by the AuroraLib plugin on enable/disable. Do not use. */
    @JvmStatic
    fun register(api: AuroraLibApi?) {
        instance = api
    }
}
