package net.auroracraft.lib.api.currency

/**
 * The standard three-tier model used by Aurora physical-item currencies,
 * smallest to largest.
 *
 * The base tier is a plain vanilla item; the two higher tiers are tagged
 * custom items (PersistentDataContainer) that cannot be faked from vanilla
 * blocks and cannot be placed. The value of each tier (in the smallest unit)
 * is provider configuration — read it via [ItemCurrency.valueOf].
 */
enum class CurrencyTier(
    /** PDC tag written on tagged tiers; null for the plain vanilla base item. */
    val tag: String?
) {
    DIAMOND(null),
    DIAMOND_BLOCK("DIAMOND_BLOCK"),
    LIQUID_DIAMOND("LIQUID_DIAMOND");

    companion object {
        @JvmStatic
        fun fromTag(tag: String): CurrencyTier? = entries.firstOrNull { it.tag == tag }
    }
}
