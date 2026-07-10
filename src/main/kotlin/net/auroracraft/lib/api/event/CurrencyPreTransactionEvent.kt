package net.auroracraft.lib.api.event

import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired before a [TransactionType.WITHDRAW] or [TransactionType.DEPOSIT]
 * touches the player's inventory. Cancelling it aborts the transaction:
 * `withdraw` returns false; `deposit` returns every item as leftover.
 *
 * Not fired for [TransactionType.CONVERT] (equal-value swap) or
 * [TransactionType.GIVE] (admin command).
 */
class CurrencyPreTransactionEvent(
    val player: Player,
    val type: TransactionType,
    /** Amount in diamonds. */
    val amount: Long,
    /** Human-readable source passed by the calling plugin, if any. */
    val reason: String?
) : Event(), Cancellable {

    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled
    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = HANDLERS

    companion object {
        private val HANDLERS = HandlerList()

        @JvmStatic
        fun getHandlerList(): HandlerList = HANDLERS
    }
}
