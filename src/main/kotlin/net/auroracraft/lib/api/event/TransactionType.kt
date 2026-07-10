package net.auroracraft.lib.api.event

/** What kind of currency movement a transaction event describes. */
enum class TransactionType {
    /** Physical currency removed from a player ([net.auroracraft.lib.api.AuroraEconomy.withdraw]). */
    WITHDRAW,

    /** Physical currency given to a player ([net.auroracraft.lib.api.AuroraEconomy.deposit]). */
    DEPOSIT,

    /** Tier conversion through the exchange ([net.auroracraft.lib.api.AuroraEconomy.convert]). */
    CONVERT,

    /** Admin give (`/auroralib give`). */
    GIVE
}
