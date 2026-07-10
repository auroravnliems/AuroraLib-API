package net.auroracraft.lib.api

import net.auroracraft.lib.api.currency.AuroraCurrency
import org.bukkit.plugin.Plugin

/**
 * The AuroraLib service — a **currency bridge**, not a currency.
 *
 * AuroraLib plays the same role for Aurora currencies that Vault plays for
 * economies: provider plugins (AuroraMarket, future Aurora plugins) register
 * the currencies they manage; consumer plugins look currencies up here and
 * never depend on a specific provider.
 *
 * ```
 * consumer plugin ──► AuroraLib (registry) ◄── provider plugin
 *      depends only on AuroraLib      registers its AuroraCurrency
 * ```
 *
 * Obtain the service via [AuroraLibProvider.get] or the Bukkit
 * `ServicesManager`:
 *
 * ```java
 * AuroraLibApi lib = AuroraLibProvider.get();
 * AuroraCurrency currency = lib.defaultCurrency();
 * ```
 */
interface AuroraLibApi {

    companion object {
        /** The API surface version — bumped when methods are added. */
        const val API_VERSION: String = "2.0"
    }

    // ---- provider side --------------------------------------------------------

    /**
     * Register a currency managed by [provider].
     *
     * Returns the **live handle** for that currency: a wrapper that fires
     * [net.auroracraft.lib.api.event.CurrencyPreTransactionEvent] /
     * [net.auroracraft.lib.api.event.CurrencyTransactionEvent] around every
     * transaction. Providers should keep and use this handle themselves (and
     * so should consumers via [currency]/[defaultCurrency]) so all money
     * movement is observable through the events.
     *
     * If the wrapped currency is an
     * [net.auroracraft.lib.api.currency.ItemCurrency], the returned handle is
     * one too.
     *
     * @throws IllegalArgumentException if a currency with the same id is
     *         already registered.
     */
    fun registerCurrency(currency: AuroraCurrency, provider: Plugin): AuroraCurrency

    /** Unregister a currency by id. Returns true if it was registered. */
    fun unregisterCurrency(id: String): Boolean

    /** Unregister every currency registered by [provider]. */
    fun unregisterAll(provider: Plugin)

    // ---- consumer side --------------------------------------------------------

    /** The registered currency with this [id] (event-firing handle), or null. */
    fun currency(id: String): AuroraCurrency?

    /**
     * The default currency: the one configured as `default-currency` in
     * AuroraLib's config, or the first registered when unset. Null when no
     * provider has registered yet.
     */
    fun defaultCurrency(): AuroraCurrency?

    /** All registered currencies (event-firing handles), registration order. */
    fun currencies(): Collection<AuroraCurrency>

    /** True if a currency with this [id] is registered. */
    fun isRegistered(id: String): Boolean

    /** The plugin that registered the currency with this [id], or null. */
    fun providerOf(id: String): Plugin?
}
