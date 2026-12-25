# AGENTS.md

Guidelines for contributors and coding agents working on **InfinityButtons 1.21.1** (`TeR1R1/InfinityButtons-1.21`).

## Environment & Toolchain

- **Java**: JDK 21 (e.g., Eclipse Temurin 21), matching `java.toolchain.languageVersion = JavaLanguageVersion.of(21)` in `build.gradle`.
- **Build tool**: Gradle `9.2.1` via the checked-in Gradle wrapper (`./gradlew`).
- **Minecraft / Mod Loader**: Minecraft `1.21.1` with NeoForge `21.1.248` (`net.neoforged.moddev` `2.0.144`).

## Verification Commands

Run the full Gradle build locally before opening a pull request:

```bash
./gradlew build
```

To match the exact CI invocation on ephemeral runners (disabling the Gradle daemon while keeping build and configuration caches enabled):

```bash
./gradlew build --no-daemon
```

> **Note on `gradlew` permissions**: If `./gradlew` is not marked executable in your checkout (file mode `100644`), invoke it via `sh ./gradlew build` or run `chmod +x gradlew` locally without committing the permission change.

## Build Output

- Compiled mod JARs are written to `build/libs/` (matching `README.md`), e.g. `build/libs/*.jar`.
- In CI (`.github/workflows/ci.yml`), `build/libs/*.jar` is uploaded as the `infinitybuttons-mod-jar` workflow artifact.

## Build Guardrails

- Do not disable or bypass `generateModMetadata` (`build.gradle`); it expands mod metadata templates into `src/main/resources` inputs during the build.
- Do not run `runGameTestServer` unless gametests are added to the repository, as NeoForge's `gameTestServer` crashes when zero gametests are registered.
