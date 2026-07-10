# AuroraLib API

Public developer API for **AuroraLib** — the currency **bridge** of the Aurora plugin family.

AuroraLib plays the same role for Aurora currencies that **Vault** plays for economies:
it manages no money of its own. *Provider* plugins (such as **AuroraMarket**, which implements the
physical diamond currency) register the currencies they manage; *consumer* plugins look currencies
up through AuroraLib and never depend on a specific provider.

```
consumer plugin ──► AuroraLib (registry) ◄── provider plugin
     depends only on AuroraLib       registers its AuroraCurrency
```

This repository contains **only the API** (`AuroraLibApi`, `AuroraCurrency`, `ItemCurrency`,
the events). Depend on it at *compile time*; the running AuroraLib plugin supplies the
implementation at runtime via `AuroraLibProvider` / the Bukkit `ServicesManager`.

[![](https://jitpack.io/v/auroravnliems/AuroraLib-API.svg)](https://jitpack.io/#auroravnliems/AuroraLib-API)

---

## Requirements

- Java 21
- Paper 1.21.4+ with **AuroraLib** installed
  ([plugin releases](https://github.com/auroravnliems/AuroraLib/releases))
- At runtime, at least one **provider** plugin that registers a currency
  (e.g. AuroraMarket) — otherwise the registry is empty

---

## Add the dependency (JitPack)

The API is published through [JitPack](https://jitpack.io). Use `compileOnly` / `provided` — never
bundle it, because the AuroraLib plugin already provides the classes at runtime.

### Gradle (Kotlin DSL — `build.gradle.kts`)

```kotlin
repositories {
    maven("https://jitpack.io")
}

dependencies {
    compileOnly("com.github.auroravnliems:AuroraLib-API:v2.0")
}
```

### Gradle (Groovy — `build.gradle`)

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.auroravnliems:AuroraLib-API:v2.0'
}
```

### Maven (`pom.xml`)

```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>

<dependency>
    <groupId>com.github.auroravnliems</groupId>
    <artifactId>AuroraLib-API</artifactId>
    <version>v2.0</version>
    <scope>provided</scope>
</dependency>
```

> The coordinate is `com.github.<user>:<repo>:<tag>`. Use a released tag (`v2.0`), a branch snapshot
> (`main-SNAPSHOT`), or a commit hash.

### Declare the dependency in your `plugin.yml`

```yaml
depend: [AuroraLib]        # hard dependency (recommended)
# or:
softdepend: [AuroraLib]    # optional — then check AuroraLibProvider.isAvailable()
```

---

## Consumer — using a currency

```java
import net.auroracraft.lib.api.AuroraLibApi;
import net.auroracraft.lib.api.AuroraLibProvider;
import net.auroracraft.lib.api.currency.AuroraCurrency;

public final class MyPlugin extends JavaPlugin {

    private AuroraCurrency money;

    @Override
    public void onEnable() {
        if (!AuroraLibProvider.isAvailable()) {
            getLogger().warning("AuroraLib is not installed — economy features disabled.");
            return;
        }
        AuroraLibApi lib = AuroraLibProvider.get();
        this.money = lib.defaultCurrency();          // or: lib.currency("diamond")
        if (money == null) {
            getLogger().warning("No currency registered yet (install a provider such as AuroraMarket).");
        }
    }
}
```

```kotlin
// Kotlin
val lib = AuroraLibProvider.get()
val money = lib.currency("diamond") ?: lib.defaultCurrency() ?: return

// Balance & transactions (amounts are in the currency's smallest unit)
if (money.has(player, 100)) {
    money.withdraw(player, 100, "shop-purchase")
    money.deposit(seller, 95, "shop-sale")
}
player.sendMessage(money.format(4420))   // e.g. "1∮ 2❖ 30◆"
```

### Physical-item features (`ItemCurrency`)

Item-based currencies (like AuroraMarket's diamond currency) implement `ItemCurrency` —
check before using tier/pouch features:

```kotlin
import net.auroracraft.lib.api.currency.CurrencyTier
import net.auroracraft.lib.api.currency.ItemCurrency

val items = money as? ItemCurrency ?: return

val tier = items.tierOf(itemStack)                          // CurrencyTier or null
val block = items.createTier(CurrencyTier.DIAMOND_BLOCK, 10)
val leftover = items.depositItems(player, 5000, "reward")   // items that didn't fit
items.convert(player, CurrencyTier.DIAMOND, CurrencyTier.DIAMOND_BLOCK, all = true)
if (!items.openPouch(player)) player.inventory.addItem(items.createPouch())
items.openExchange(player)
```

### Listening to transactions

Every currency handle AuroraLib hands out fires these events around each transaction —
whichever plugin initiated it:

```kotlin
@EventHandler
fun onPreSpend(e: CurrencyPreTransactionEvent) {
    if (e.type == TransactionType.WITHDRAW && inArena(e.player)) e.isCancelled = true
}

@EventHandler
fun onMoved(e: CurrencyTransactionEvent) {
    log.info("${e.player.name}: ${e.type} ${e.amount} ${e.currency.id} (${e.reason ?: "?"})")
}
```

> **Thread-safety:** currency implementations may touch live player inventories —
> **call every method from the server main thread only.**

---

## Provider — registering your own currency

Implement `AuroraCurrency` (or `ItemCurrency` for physical money) and register it on enable.
**Keep and use the returned handle** — it is the event-firing wrapper consumers also receive:

```kotlin
class MyCurrency : AuroraCurrency {
    override val id = "gems"
    override val displayName = "<light_purple>Gems</light_purple>"
    override fun balance(player: Player): Long { /* ... */ }
    override fun withdraw(player: Player, amount: Long, reason: String?): Boolean { /* ... */ }
    override fun deposit(player: Player, amount: Long, reason: String?): Boolean { /* ... */ }
    override fun format(amount: Long) = "$amount✦"
    override fun formatPlain(amount: Long) = "$amount gems"
}

override fun onEnable() {
    val handle = AuroraLibProvider.get().registerCurrency(MyCurrency(), this)
    // use `handle` for your own transactions so they fire the AuroraLib events
}
```

Currencies are unregistered automatically when the provider plugin disables
(or call `unregisterCurrency(id)` / `unregisterAll(plugin)` yourself).

---

## API reference

### `AuroraLibApi`

| Method | Description |
|---|---|
| `AuroraCurrency registerCurrency(AuroraCurrency, Plugin)` | Register a currency; returns the event-firing handle. Throws if the id is taken. |
| `boolean unregisterCurrency(String id)` | Remove a currency from the registry. |
| `void unregisterAll(Plugin)` | Remove everything a provider registered. |
| `AuroraCurrency currency(String id)` | Look a currency up by id, or `null`. |
| `AuroraCurrency defaultCurrency()` | The configured default (AuroraLib `config.yml`) or the first registered; `null` when empty. |
| `Collection<AuroraCurrency> currencies()` | All registered currencies, in registration order. |
| `boolean isRegistered(String id)` | Is a currency with this id registered? |
| `Plugin providerOf(String id)` | The plugin that registered the currency, or `null`. |
| `String API_VERSION` | Constant — the API surface version (`"2.0"`). |

### `AuroraCurrency`

| Member | Description |
|---|---|
| `String id` / `String displayName` | Unique lowercase id · display name (may contain MiniMessage). |
| `long balance(Player)` / `boolean has(Player, long)` | Balance in the smallest unit / affordability check. |
| `boolean withdraw(Player, long[, String reason])` | Remove money. `false` if unaffordable or the pre-event was cancelled. |
| `boolean deposit(Player, long[, String reason])` | Give money. `false` only if the pre-event was cancelled. |
| `String format(long)` / `String formatPlain(long)` | Styled / plain-text amount formatting. |

### `ItemCurrency` (extends `AuroraCurrency`)

| Member | Description |
|---|---|
| `CurrencyTier tierOf(ItemStack)` / `boolean isCurrency(ItemStack)` | Recognize currency items. |
| `boolean hasTag(ItemStack)` | Item carries the currency PDC tag (tagged tiers only). |
| `long valueOf(CurrencyTier)` / `long conversionRate(upper, lower)` | Configured tier value / exchange rate. |
| `long countTier(Player, CurrencyTier)` | Items of one tier the player carries. |
| `long convert(Player, from, to, boolean all)` | Exchange tiers (the only upward merge). Returns conversions done. |
| `ItemStack createTier(CurrencyTier, int)` / `List<ItemStack> toItems(long)` | Build currency items. |
| `List<ItemStack> depositItems(Player, long[, String reason])` | Deposit reporting undelivered leftovers. |
| `boolean isPouch(ItemStack)` / `ItemStack createPouch()` / `boolean hasPouch(Player)` | Money pouch. |
| `boolean openPouch(Player)` / `void openExchange(Player)` | Open the provider's GUIs. |
| `long contentsValue(ItemStack)` | Value of the currency inside a bundle/pouch. |

### `CurrencyTier`

`DIAMOND` (vanilla base) · `DIAMOND_BLOCK` (tagged) · `LIQUID_DIAMOND` (tagged) — the standard
three-tier model of Aurora item currencies. Values are provider configuration (`valueOf(tier)`).

### Events (`net.auroracraft.lib.api.event`)

| Event | Cancellable | Fired |
|---|---|---|
| `CurrencyPreTransactionEvent` | ✅ | before a `WITHDRAW` / `DEPOSIT` moves money |
| `CurrencyTransactionEvent` | — | after a successful `WITHDRAW` / `DEPOSIT` / `CONVERT` |
| `CurrencyRegisteredEvent` | — | after a provider registered a currency |
| `CurrencyUnregisteredEvent` | — | after a currency left the registry |

Transaction events carry `currency`, `player`, `type` (`TransactionType`), `amount` and the
free-form `reason` supplied by the calling plugin.

---

## Versioning

Tags follow the API surface version. **The classes here are kept identical to the copy shipped
inside the AuroraLib plugin** (same package `net.auroracraft.lib.api`, built from the plugin repo's
[`:api` module](https://github.com/auroravnliems/AuroraLib/tree/main/api)), so code compiled against
a tag resolves against the classes the plugin loads at runtime. Pin a released tag in production;
bump it when you adopt new API methods.

| Tag | Notes |
|---|---|
| `v2.0` | Registry redesign — AuroraLib is a Vault-style bridge; providers register `AuroraCurrency`/`ItemCurrency`. |
| `v1.0` | Legacy — single built-in `AuroraEconomy` (currency lived inside AuroraLib). |
