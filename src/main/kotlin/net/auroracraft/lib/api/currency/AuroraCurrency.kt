package net.auroracraft.lib.api.currency

import org.bukkit.entity.Player

/**
 * One currency managed by an Aurora provider plugin.
 *
 * AuroraLib itself does not implement any currency — provider plugins
 * (e.g. **AuroraMarket** with its physical diamond currency) implement this
 * interface and register it through
 * [net.auroracraft.lib.api.AuroraLibApi.registerCurrency]. Consumer plugins
 * never talk to the provider directly; they look the currency up through
 * AuroraLib, exactly like economy plugins behind Vault.
 *
 * All amounts are expressed in the currency's smallest unit (for the diamond
 * currency: 1 = one diamond).
 *
 * **Threading:** implementations may touch live player inventories — call
 * every method from the server main thread only.
 */
interface AuroraCurrency {

    /** Unique lowercase identifier, e.g. `"diamond"`. */
    val id: String

    /** Human-readable display name, e.g. `"Diamond"`. May contain MiniMessage. */
    val displayName: String

    // ---- balance ------------------------------------------------------------

    /** The player's total balance, in the smallest unit. */
    fun balance(player: Player): Long

    /** True if the player can afford [amount]. */
    fun has(player: Player, amount: Long): Boolean = balance(player) >= amount

    // ---- transactions ---------------------------------------------------------

    /**
     * Remove [amount] from the player. Returns false if the player cannot
     * afford it or the transaction was cancelled (see
     * [net.auroracraft.lib.api.event.CurrencyPreTransactionEvent]).
     */
    fun withdraw(player: Player, amount: Long, reason: String? = null): Boolean

    /**
     * Give [amount] to the player. Returns false only if the transaction was
     * cancelled; providers decide how to deliver value that does not fit
     * (e.g. dropping physical items at the player's feet).
     */
    fun deposit(player: Player, amount: Long, reason: String? = null): Boolean

    // ---- formatting -----------------------------------------------------------

    /**
     * Format an amount for chat/GUIs using the provider's style
     * (e.g. `"2∮ 5❖ 30◆"`). May contain MiniMessage tags.
     */
    fun format(amount: Long): String

    /** [format] with all tags/colors stripped — safe for plain-text contexts. */
    fun formatPlain(amount: Long): String
}
