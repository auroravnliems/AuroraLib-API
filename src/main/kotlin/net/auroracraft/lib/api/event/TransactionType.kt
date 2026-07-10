package net.auroracraft.lib.api.event

/** What kind of money movement a transaction event describes. */
enum class TransactionType {
    /** Currency removed from a player ([net.auroracraft.lib.api.currency.AuroraCurrency.withdraw]). */
    WITHDRAW,

    /** Currency given to a player ([net.auroracraft.lib.api.currency.AuroraCurrency.deposit]). */
    DEPOSIT,

    /** Tier conversion ([net.auroracraft.lib.api.currency.ItemCurrency.convert]). */
    CONVERT
}
