package net.auroracraft.lib.api.currency

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/**
 * An [AuroraCurrency] whose money exists as **real items** in player
 * inventories (no virtual balance): tiered currency items, a money pouch and
 * an exchange GUI. AuroraMarket's diamond currency is the reference
 * implementation.
 *
 * Consumers that only need generic money should stay on [AuroraCurrency];
 * check `currency is ItemCurrency` (Java: `instanceof`) before using the
 * physical-item features.
 */
interface ItemCurrency : AuroraCurrency {

    // ---- item recognition -----------------------------------------------------

    /** The tier of an item, or null if it is not currency. */
    fun tierOf(item: ItemStack?): CurrencyTier?

    /** True if [item] is a currency item of any tier. */
    fun isCurrency(item: ItemStack?): Boolean = tierOf(item) != null

    /**
     * True if the item carries the currency PDC tag (tagged tiers only — the
     * plain vanilla base item is currency but carries no tag). Useful e.g. to
     * block placing tagged currency blocks or listing currency on a market.
     */
    fun hasTag(item: ItemStack?): Boolean

    // ---- tiers ------------------------------------------------------------------

    /** The configured value of one item of [tier], in the smallest unit. */
    fun valueOf(tier: CurrencyTier): Long

    /** Items of [lower] one unit of [upper] is worth (e.g. block -> 65 diamonds). */
    fun conversionRate(upper: CurrencyTier, lower: CurrencyTier): Long

    /** How many items of [tier] the player carries (loose or inside bundles). */
    fun countTier(player: Player, tier: CurrencyTier): Long

    /**
     * Convert between two tiers — the only way currency merges upward.
     * Converts once, or as often as possible with [all]. Returns the number of
     * conversions done (0 = not enough items). Results that don't fit in the
     * inventory are dropped at the player's feet, never destroyed.
     */
    fun convert(player: Player, from: CurrencyTier, to: CurrencyTier, all: Boolean): Long

    // ---- item construction ------------------------------------------------------

    /** A fresh currency item of [tier] with the given stack [amount] (1-64). */
    fun createTier(tier: CurrencyTier, amount: Int): ItemStack

    /**
     * Break [amount] into physical currency stacks, largest tiers first.
     * Does not touch any inventory.
     */
    fun toItems(amount: Long): List<ItemStack>

    /**
     * [deposit] variant that reports delivery: pays out as physical items
     * (largest tiers first) and returns the items that did **not** fit in the
     * inventory (empty = everything delivered). Returns [toItems] of the full
     * amount if the transaction was cancelled.
     */
    fun depositItems(player: Player, amount: Long, reason: String? = null): List<ItemStack>

    // ---- money pouch --------------------------------------------------------------

    /** True for the tagged money-pouch item (current and legacy versions). */
    fun isPouch(item: ItemStack?): Boolean

    /** A new, empty money pouch item. */
    fun createPouch(): ItemStack

    /** True if the player carries at least one pouch. */
    fun hasPouch(player: Player): Boolean

    /**
     * Open the player's money-pouch GUI (first pouch found in the inventory).
     * Returns false if the player has no pouch or the pouch system is disabled.
     */
    fun openPouch(player: Player): Boolean

    /** Value of the currency stored inside a bundle/pouch item. */
    fun contentsValue(item: ItemStack?): Long

    // ---- ui -------------------------------------------------------------------------

    /** Open the tier-exchange GUI for the player. */
    fun openExchange(player: Player)
}
