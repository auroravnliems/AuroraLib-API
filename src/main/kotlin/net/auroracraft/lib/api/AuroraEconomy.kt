package net.auroracraft.lib.api

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * The AuroraCraft physical-item currency, provided by the AuroraLib plugin.
 *
 * Currency only ever exists as real items: loose in the inventory or stored
 * inside vanilla bundles / the money pouch (they stay material there — never
 * converted to a stored number). Payments remove the fewest items possible,
 * smallest tier first, and change is given by breaking a larger tier down.
 * Tiers are never merged upward automatically; converting up happens only
 * through the exchange GUI ([openExchange]) or [convert].
 *
 * Obtain an instance with [AuroraLibProvider.get] or through Bukkit's
 * ServicesManager:
 *
 * ```java
 * AuroraEconomy eco = AuroraLibProvider.get();
 * // or
 * RegisteredServiceProvider<AuroraEconomy> reg =
 *     Bukkit.getServicesManager().getRegistration(AuroraEconomy.class);
 * ```
 *
 * All methods must be called from the server main thread — they touch live
 * player inventories.
 */
interface AuroraEconomy {

    companion object {
        /** The API surface version — bump when methods are added. */
        const val API_VERSION: String = "1.0"
    }

    // ---- recognition --------------------------------------------------------

    /** The tier of an item, or null if it is not currency. */
    fun tierOf(item: ItemStack?): CurrencyTier?

    /** True if [item] is a currency item of any tier. */
    fun isCurrency(item: ItemStack?): Boolean

    /**
     * True if the item carries the currency PDC tag (tagged tiers only —
     * a plain vanilla diamond is currency but carries no tag). Used e.g.
     * to block placing tagged currency blocks.
     */
    fun hasTag(item: ItemStack?): Boolean

    /** The configured value of one item of [tier], in diamonds. */
    fun valueOf(tier: CurrencyTier): Long

    /** Items of [lower] one unit of [upper] is worth (e.g. block -> 65 diamonds). */
    fun conversionRate(upper: CurrencyTier, lower: CurrencyTier): Long

    // ---- balance ------------------------------------------------------------

    /**
     * Sum of currency items across the player's inventory (in diamonds),
     * including currency stored inside bundles / the money pouch.
     */
    fun balance(player: Player): Long

    /** True if the player carries at least [amount] (in diamonds). */
    fun has(player: Player, amount: Long): Boolean

    /** How many items of [tier] the player carries (loose or inside bundles). */
    fun countTier(player: Player, tier: CurrencyTier): Long

    // ---- transactions -------------------------------------------------------

    /**
     * Take [amount] (in diamonds) from the player as physical items. Smallest
     * tiers are spent first; at most one larger item is broken for change.
     * Fires a cancellable pre-event; returns false if cancelled or the player
     * cannot afford it.
     */
    fun withdraw(player: Player, amount: Long): Boolean

    /** [withdraw] with a human-readable [reason] passed to the transaction events. */
    fun withdraw(player: Player, amount: Long, reason: String?): Boolean

    /**
     * Give [amount] (in diamonds) to the player as physical currency items
     * (largest tiers first, to save inventory space). Returns the items that
     * did not fit in the inventory (empty when everything fit). If the
     * cancellable pre-event is cancelled, all items are returned as leftover.
     */
    fun deposit(player: Player, amount: Long): List<ItemStack>

    /** [deposit] with a human-readable [reason] passed to the transaction events. */
    fun deposit(player: Player, amount: Long, reason: String?): List<ItemStack>

    /**
     * Convert between two tiers — the only way currency merges upward.
     * Converts once, or as often as possible with [all]. Returns the number of
     * conversions done (0 = not enough items). Results that don't fit in the
     * inventory are dropped at the player's feet, never destroyed.
     */
    fun convert(player: Player, from: CurrencyTier, to: CurrencyTier, all: Boolean): Long

    // ---- item construction --------------------------------------------------

    /** A fresh currency item of [tier] with the given stack [amount] (1-64). */
    fun createTier(tier: CurrencyTier, amount: Int): ItemStack

    /**
     * Break [amount] (in diamonds) into physical currency stacks, largest
     * tiers first. Does not touch any inventory.
     */
    fun toItems(amount: Long): List<ItemStack>

    // ---- money pouch --------------------------------------------------------

    /** True for the tagged money pouch item (current and legacy versions). */
    fun isPouch(item: ItemStack?): Boolean

    /** A new, empty money pouch item. */
    fun createPouch(): ItemStack

    /** True if the player carries at least one pouch. */
    fun hasPouch(player: Player): Boolean

    /**
     * Open the player's money pouch GUI (first pouch found in the inventory).
     * Returns false if the player has no pouch or the pouch system is disabled.
     */
    fun openPouch(player: Player): Boolean

    /** Value (in diamonds) of the currency stored inside a bundle/pouch item. */
    fun contentsValue(item: ItemStack?): Long

    // ---- ui -----------------------------------------------------------------

    /** Open the Wynncraft-style currency exchange GUI for the player. */
    fun openExchange(player: Player)

    // ---- formatting ---------------------------------------------------------

    /**
     * Format an amount (in diamonds) as a MiniMessage string using the
     * configured tier symbols, e.g. `"2∮ 5❖ 30◆"`.
     */
    fun format(amount: Long): String

    /** [format] with colors/tags stripped — safe for plain-text contexts. */
    fun formatPlain(amount: Long): String
}
