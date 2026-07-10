package net.auroracraft.lib.api.event

import net.auroracraft.lib.api.currency.AuroraCurrency
import org.bukkit.event.Event
import org.bukkit.event.HandlerList
import org.bukkit.plugin.Plugin

/**
 * Fired after a provider registered a currency with AuroraLib. Useful for
 * consumers that soft-depend on a provider and want to hook the moment its
 * currency becomes available.
 */
class CurrencyRegisteredEvent(
    /** The event-firing handle — the same instance the registry hands out. */
    val currency: AuroraCurrency,
    /** The plugin that registered it. */
    val provider: Plugin
) : Event() {

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
