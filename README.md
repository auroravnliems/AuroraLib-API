# AuroraLib API

Public developer API for the **AuroraLib** Paper plugin — the shared *physical-item* currency core
of the Aurora plugin family (3-tier diamond currency, money pouch, exchange GUI).

This repository contains **only the `AuroraEconomy` interface** (plus `AuroraLibProvider`,
`CurrencyTier` and the transaction events). Depend on it at *compile time* to interact with the
currency; the running AuroraLib plugin supplies the implementation at runtime via
`AuroraLibProvider` / the Bukkit `ServicesManager`.

[![](https://jitpack.io/v/auroravnliems/AuroraLib-API.svg)](https://jitpack.io/#auroravnliems/AuroraLib-API)

---

## Requirements

- Java 21
- Paper 1.21.4+ with **AuroraLib** installed on the server
  ([plugin releases](https://github.com/auroravnliems/AuroraLib/releases))
- A server API on the classpath (Paper) — the interface references `org.bukkit.entity.Player` / `ItemStack`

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
    compileOnly("com.github.auroravnliems:AuroraLib-API:v1.0")
}
```

### Gradle (Groovy — `build.gradle`)

```groovy
repositories {
    maven { url 'https://jitpack.io' }
}

dependencies {
    compileOnly 'com.github.auroravnliems:AuroraLib-API:v1.0'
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
    <version>v1.0</version>
    <scope>provided</scope>
</dependency>
```

> The coordinate is `com.github.<user>:<repo>:<tag>`. Use a released tag (`v1.0`), a branch snapshot
> (`main-SNAPSHOT`), or a commit hash.

### Declare the dependency in your `plugin.yml`

```yaml
depend: [AuroraLib]        # hard dependency (recommended)
# or:
softdepend: [AuroraLib]    # optional — then check AuroraLibProvider.isAvailable()
```

---

## Getting the API instance

The plugin registers one implementation in the Bukkit `ServicesManager` and mirrors it through the
static `AuroraLibProvider`.

```java
import net.auroracraft.lib.api.AuroraEconomy;
import net.auroracraft.lib.api.AuroraLibProvider;

public final class MyPlugin extends JavaPlugin {

    private AuroraEconomy eco;

    @Override
    public void onEnable() {
        if (!AuroraLibProvider.isAvailable()) {
            getLogger().warning("AuroraLib is not installed — economy features disabled.");
            return;
        }
        this.eco = AuroraLibProvider.get();
        getLogger().info("Hooked AuroraEconomy v" + AuroraEconomy.API_VERSION);
    }
}
```

```kotlin
// Kotlin
val eco = AuroraLibProvider.get()
```

---

## Usage examples

```kotlin
// Balance & checks (amounts are always in DIAMONDS, the smallest tier)
val balance: Long = eco.balance(player)
if (eco.has(player, 100)) {
    eco.withdraw(player, 100, "shop-purchase")   // physical items removed, change given back
    eco.deposit(seller, 95, "shop-sale")         // paid out as physical items
}

// Pretty formatting with the configured tier symbols: "1∮ 2❖ 30◆"
player.sendMessage(eco.format(4420))

// Recognize / create currency items
val tier = eco.tierOf(item)                       // CurrencyTier or null
val block = eco.createTier(CurrencyTier.DIAMOND_BLOCK, 10)
val stacks = eco.toItems(5000)                    // split an amount into item stacks

// Tier conversion & rates (65◆ = 1❖, 65❖ = 1∮ by default)
val rate = eco.conversionRate(CurrencyTier.DIAMOND_BLOCK, CurrencyTier.DIAMOND)
eco.convert(player, CurrencyTier.DIAMOND, CurrencyTier.DIAMOND_BLOCK, all = true)

// Money pouch & built-in GUIs
if (!eco.openPouch(player)) player.inventory.addItem(eco.createPouch())
eco.openExchange(player)                          // the /changemarket GUI
```

Listen to transactions (quests, logging, statistics — or cancel them):

```kotlin
@EventHandler
fun onPreSpend(e: CurrencyPreTransactionEvent) {
    if (e.type == TransactionType.WITHDRAW && inArena(e.player)) e.isCancelled = true
}

@EventHandler
fun onSpend(e: CurrencyTransactionEvent) {
    log.info("${e.player.name} moved ${e.amount}◆ (${e.type}, ${e.reason ?: "?"})")
}
```

> **Thread-safety:** every `AuroraEconomy` method touches live player inventories —
> **call them from the server main thread only.**

---

## API reference

### `AuroraEconomy`

| Method | Description |
|---|---|
| `long balance(Player)` | Total carried value in diamonds — includes currency inside bundles/pouch. |
| `boolean has(Player, long)` | Can the player afford the amount? |
| `boolean withdraw(Player, long[, String reason])` | Remove physical currency, smallest tiers first; change is broken down automatically. `false` if unaffordable or the pre-event was cancelled. |
| `List<ItemStack> deposit(Player, long[, String reason])` | Pay out as physical items (largest tiers first). Returns what did not fit the inventory. |
| `long convert(Player, CurrencyTier from, CurrencyTier to, boolean all)` | Exchange tiers (the only upward merge). Returns conversions done. |
| `CurrencyTier tierOf(ItemStack)` / `boolean isCurrency(ItemStack)` | Recognize currency items. |
| `boolean hasTag(ItemStack)` | Item carries the currency PDC tag (custom tiers only). |
| `long valueOf(CurrencyTier)` / `long conversionRate(upper, lower)` | Configured tier value / exchange rate. |
| `long countTier(Player, CurrencyTier)` | Items of one tier the player carries. |
| `ItemStack createTier(CurrencyTier, int)` / `List<ItemStack> toItems(long)` | Build currency items. |
| `boolean isPouch(ItemStack)` / `ItemStack createPouch()` / `boolean hasPouch(Player)` | Money pouch. |
| `boolean openPouch(Player)` / `void openExchange(Player)` | Open the built-in GUIs. |
| `long contentsValue(ItemStack)` | Value of the currency stored inside a bundle/pouch. |
| `String format(long)` / `String formatPlain(long)` | `"2∮ 5❖ 30◆"` as MiniMessage / plain text. |
| `String API_VERSION` | Constant — the API surface version (`"1.0"`). |

### `AuroraLibProvider`

`get()` (throws if AuroraLib is absent) · `getOrNull()` · `isAvailable()` — all `@JvmStatic`.

### `CurrencyTier`

`DIAMOND` (vanilla, value 1) · `DIAMOND_BLOCK` (tagged, 65) · `LIQUID_DIAMOND` (tagged, 4225) —
values come from the AuroraLib config; read them via `valueOf(tier)`.

### Events (`net.auroracraft.lib.api.event`)

| Event | Cancellable | Fired |
|---|---|---|
| `CurrencyPreTransactionEvent` | ✅ | before a `WITHDRAW` / `DEPOSIT` touches the inventory |
| `CurrencyTransactionEvent` | — | after a successful `WITHDRAW` / `DEPOSIT` / `CONVERT` / `GIVE` |

Both carry `player`, `type` (`TransactionType`), `amount` (in diamonds) and the free-form `reason`
string supplied by the calling plugin.

---

## Versioning

Tags follow the API surface version. **The classes here are kept identical to the copy shipped
inside the AuroraLib plugin** (same package `net.auroracraft.lib.api`, built from the plugin repo's
[`:api` module](https://github.com/auroravnliems/AuroraLib/tree/main/api)), so code compiled against
a tag resolves against the classes the plugin loads at runtime. Pin a released tag in production;
bump it when you adopt new API methods.
