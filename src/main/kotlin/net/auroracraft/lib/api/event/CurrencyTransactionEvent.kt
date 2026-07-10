package net.auroracraft.lib.api.event

import net.auroracraft.lib.api.currency.AuroraCurrency
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired after a currency transaction completed successfully. Informational
 * only (not cancellable) — use it for logging, statistics, quests, etc.
 *
 * For [TransactionType.CONVERT] the amount is the total value converted;
 * for the other types it is the amount moved.
 */
class CurrencyTransactionEvent(
    /** The currency that moved (the registered handle). */
    val currency: AuroraCurrency,
    val player: Player,
    val type: TransactionType,
    /** Amount in the currency's smallest unit. */
    val amount: Long,
    /** Free-form source passed by the calling plugin, if any. */
    val reason: String?
) : Event() {

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
