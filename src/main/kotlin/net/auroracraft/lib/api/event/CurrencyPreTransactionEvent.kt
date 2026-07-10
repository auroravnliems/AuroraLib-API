package net.auroracraft.lib.api.event

import net.auroracraft.lib.api.currency.AuroraCurrency
import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.event.HandlerList

/**
 * Fired before a [TransactionType.WITHDRAW] or [TransactionType.DEPOSIT]
 * touches the player. Cancelling it aborts the transaction: `withdraw` /
 * `deposit` return false and no money moves.
 *
 * Fired by the event-firing handle AuroraLib wraps around every registered
 * currency (see [net.auroracraft.lib.api.AuroraLibApi.registerCurrency]) —
 * transactions made through the registry are always observable here.
 *
 * Not fired for [TransactionType.CONVERT] (an equal-value swap).
 */
class CurrencyPreTransactionEvent(
    /** The currency being moved (the registered handle). */
    val currency: AuroraCurrency,
    val player: Player,
    val type: TransactionType,
    /** Amount in the currency's smallest unit. */
    val amount: Long,
    /** Free-form source passed by the calling plugin, if any. */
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
