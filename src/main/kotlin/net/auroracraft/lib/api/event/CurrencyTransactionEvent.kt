package net.auroracraft.lib.api.event

import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a currency transaction completed successfully. Informational
 * only (not cancellable) — use it for logging, statistics, quests, etc.
 *
 * For [TransactionType.CONVERT] the amount is the total value converted
 * (in diamonds); for the other types it is the amount moved.
 */
class CurrencyTransactionEvent(
    val player: Player,
    val type: TransactionType,
    /** Amount in diamonds. */
    val amount: Long,
    /** Human-readable source passed by the calling plugin, if any. */
    val reason: String?
) : Event() {

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
