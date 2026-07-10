package net.auroracraft.lib.api

/**
 * Currency tiers, smallest to largest.
 *
 * [DIAMOND] is the plain vanilla item; the two higher tiers are tagged custom
 * items (PersistentDataContainer) that cannot be faked from vanilla blocks and
 * cannot be placed. The internal value of each tier (in diamonds) comes from
 * the AuroraLib config and is exposed through [AuroraEconomy.valueOf].
 */
enum class CurrencyTier(
    /** PDC tag written on tagged tiers; null for the plain vanilla diamond. */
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
