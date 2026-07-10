package net.auroracraft.lib.api

/**
 * Static access to the [AuroraEconomy] service.
 *
 * ```kotlin
 * val eco = AuroraLibProvider.get()
 * ```
 * ```java
 * AuroraEconomy eco = AuroraLibProvider.get();
 * ```
 *
 * The service is registered while the AuroraLib plugin is enabled. Plugins
 * using it should declare `depend: [AuroraLib]` (or `softdepend` and check
 * [isAvailable]).
 */
object AuroraLibProvider {

    @Volatile
    private var instance: AuroraEconomy? = null

    /** The economy service. Throws [IllegalStateException] if AuroraLib is not enabled. */
    @JvmStatic
    fun get(): AuroraEconomy =
        instance ?: throw IllegalStateException(
            "AuroraLib is not enabled — add 'depend: [AuroraLib]' to your plugin.yml"
        )

    /** The economy service, or null if AuroraLib is not enabled. */
    @JvmStatic
    fun getOrNull(): AuroraEconomy? = instance

    @JvmStatic
    fun isAvailable(): Boolean = instance != null

    /** Internal — called by the AuroraLib plugin on enable/disable. Do not use. */
    @JvmStatic
    fun register(economy: AuroraEconomy?) {
        instance = economy
    }
}
