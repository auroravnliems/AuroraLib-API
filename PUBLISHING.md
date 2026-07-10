# Publishing & updating the public API (JitPack)

This API is distributed to other developers through **JitPack** — free, no token or paid account
needed. The idea: push the repo to GitHub → create a **release/tag** → JitPack builds that tag
automatically → everyone adds `com.github.<user>:AuroraLib-API:<tag>` to their project.

---

## A. First upload

1. **Create a GitHub repo** named `AuroraLib-API` (Public).

2. **Push this folder** (open a terminal inside `AuroraLib-API`):
   ```bash
   git init
   git add .
   git commit -m "AuroraLib API v2.0"
   git branch -M main
   git remote add origin https://github.com/auroravnliems/AuroraLib-API.git
   git push -u origin main
   ```

3. **Create the release/tag**:
   ```bash
   git tag v2.0
   git push origin v2.0
   ```

4. **Trigger the JitPack build**:
   - Go to https://jitpack.io → paste `https://github.com/auroravnliems/AuroraLib-API` → *Look up*.
   - Click **Get it** on the tag row. Wait for the log to turn green (`BUILD SUCCESS`), ~1–2 minutes
     the first time.
   - If it turns red: open the log (usually a JDK issue — `jitpack.yml` already pins `openjdk21`).

5. **Done.** Consumers use:
   ```kotlin
   repositories { maven("https://jitpack.io") }
   dependencies { compileOnly("com.github.auroravnliems:AuroraLib-API:v2.0") }
   ```

---

## B. Releasing an API update

When you add/change methods in the API (or add events):

1. **Sync the sources** — important: the code here **must be identical** to the `api` module in the
   plugin repo (`AuroraLib/api/src/main/kotlin/net/auroracraft/lib/api/`, same package
   `net.auroracraft.lib.api`). Edit in the plugin repo, then copy verbatim here (or the other way
   round). If the signatures drift apart, code still compiles but throws `NoSuchMethodError` at
   runtime.

2. Bump `version` in `build.gradle.kts` and the `API_VERSION` constant in `AuroraLibApi`
   (e.g. `2.1`).

3. Commit + push + tag:
   ```bash
   git add .
   git commit -m "API v2.1: add ..."
   git push
   git tag v2.1 && git push origin v2.1
   ```

4. Rebuild the **AuroraLib plugin** (so the plugin jar ships the new classes) and publish a new
   plugin release.

5. Consumers only change the version: `...:AuroraLib-API:v2.1`.

> Tip: stay backward compatible — **only add** methods (Kotlin: give them default
> implementations), avoid removing/changing existing signatures. For quick testing without a tag,
> use the `main-SNAPSHOT` version.

---

## C. Single-source note

The source of truth for the API is the `:api` module inside the `AuroraLib` plugin repo. This repo
is a mirror that exists so JitPack gets a clean coordinate
(`com.github.auroravnliems:AuroraLib-API`). The manual copy in step B.1 is all it takes; if you
ever want a single source, JitPack can also build the plugin repo's submodule directly (the
coordinate just gets longer: `com.github.auroravnliems.AuroraLib:api:<tag>`).
