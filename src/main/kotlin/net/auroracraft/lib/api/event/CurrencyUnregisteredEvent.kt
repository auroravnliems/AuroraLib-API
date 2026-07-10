package net.auroracraft.lib.api.event

import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a currency was removed from the AuroraLib registry (provider
 * unregistered it or was disabled). Consumers holding its handle should stop
 * using it.
 */
class CurrencyUnregisteredEvent(
    /** Id of the currency that is no longer available. */
    val currencyId: String
) : Event() {

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
