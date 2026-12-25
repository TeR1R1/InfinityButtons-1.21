# InfinityButtons-1.21 Contributor & Agent Guide

Guidelines for contributors and coding agents working on **InfinityButtons 1.21.1** (`TeR1R1/InfinityButtons-1.21`).

## Project Overview & Environment

- **Platform**: Stonecutter (`dev.kikugie.stonecutter` `0.9.8`, Groovy DSL) multi-version NeoForge project targeting Minecraft `1.21.1`, `1.21.4`, and `1.21.5` with `1.21.1` as the `vcsVersion` / active version (`settings.gradle`, `stonecutter.gradle`, `build.gradle`, `gradle.properties`, `versions/<mc_version>/gradle.properties`)
- **Targets**: Minecraft `1.21.1` (NeoForge `21.1.248`), `1.21.4` (NeoForge `21.4.161`), and `1.21.5` (NeoForge `21.5.101`) using `net.neoforged.moddev` `2.0.144`
- **Language / Runtime**: Java 21 (e.g., Eclipse Temurin 21, matching `java.toolchain.languageVersion = JavaLanguageVersion.of(21)` in `build.gradle`), UTF-8, LF line endings
- **Build Tool**: Gradle `9.2.1` via the checked-in Gradle wrapper (`./gradlew`, `gradle/wrapper/gradle-wrapper.properties`) with `org.gradle.caching=true` and `org.gradle.configuration-cache=true`

## Local Verification Commands

Run these commands from the repository root before opening or updating a pull request:

- **Full multi-version Gradle build** (compiles Java, runs `check` including JUnit 5 unit tests, Checkstyle, and JSON validation, packages versioned mod JARs, and collects them into `build/libs/`):
  ```bash
  ./gradlew chiseledBuild
  ```
- **CI parity build** (matches `.github/workflows/ci.yml` on ephemeral runners by disabling the Gradle daemon while keeping build and configuration caches enabled):
  ```bash
  ./gradlew chiseledBuild --no-daemon
  ```
- **Full multi-version verification suite** (compiles `main`, `test`, and `gametest` Java, runs JUnit 5 `test`, `checkstyleMain`, `checkstyleTest`, `checkstyleGametest`, and `validateResourceJson` across all Stonecutter versions):
  ```bash
  ./gradlew chiseledCheck
  ```
- **Version-specific unit tests, static checks, and headless GameTests** (e.g. for `1.21.1`, `1.21.4`, or `1.21.5`):
  ```bash
  ./gradlew :1.21.1:test --no-daemon
  ./gradlew :1.21.1:checkstyleMain :1.21.1:checkstyleTest :1.21.1:checkstyleGametest
  ./gradlew :1.21.1:validateResourceJson
  ./gradlew :1.21.1:runGameTestServer --no-daemon
  ./gradlew :1.21.4:runGameTestServer --no-daemon
  ./gradlew :1.21.5:runGameTestServer --no-daemon
  ```
- **Opt-in multi-mod compatibility GameTests** (attaches optional third-party compat mod JARs strictly to `localRuntime` without affecting production JARs or published dependencies; omit `-PcompatRuntimeMods` to use all server-safe compat mods configured for the active MC version):
  ```bash
  ./gradlew :1.21.1:runGameTestServer -PcompatRuntime=true --no-daemon
  ./gradlew :1.21.1:runGameTestServer -PcompatRuntime=true -PcompatRuntimeMods=jade,jei --no-daemon
  ./gradlew :1.21.4:runGameTestServer -PcompatRuntime=true -PcompatRuntimeMods=jade,jei --no-daemon
  ./gradlew :1.21.5:runGameTestServer -PcompatRuntime=true -PcompatRuntimeMods=jade,jei --no-daemon
  ```

## Source Layout & Build Output

- **Main mod sources**: `src/main/java` and `src/main/resources` (shared across Stonecutter versions with version directives where needed).
- **JUnit 5 unit tests**: `src/test/java` (configured with JUnit Jupiter, explicit `junit-platform-launcher` for Gradle 9, and `neoForge.unitTest`). Executed automatically during `./gradlew chiseledCheck` and `./gradlew chiseledBuild`.
- **Isolated GameTests**: `src/gametest/java` and `src/gametest/resources` (e.g. `data/infinitybuttons/structure/empty.nbt`). Compiled and Checkstyle-checked during `check`, loaded in `runGameTestServer` (and in CI), and excluded from production mod JARs.
- **Version-specific properties**: `versions/<mc_version>/gradle.properties`.
- Compiled versioned mod JARs are written to `versions/<mc_version>/build/libs/` and collected into root `build/libs/` (e.g. `build/libs/infinitybuttons-<mod_version>-<mc_version>.jar`). Production JARs must not contain `net/larsmans/infinitybuttons/gametest/` classes or test-only structures such as `data/infinitybuttons/structure/empty.nbt`.
- In CI (`.github/workflows/ci.yml`), `./gradlew chiseledBuild --no-daemon` and headless `runGameTestServer --no-daemon` for `1.21.1`, `1.21.4`, and `1.21.5` all run on every push and pull request, and `build/libs/*.jar` is uploaded as the `infinitybuttons-mod-jar` workflow artifact.

## Quality Guardrails & Configuration Files

- **`config/checkstyle/checkstyle.xml`**: Strict Checkstyle rules enforced on `src/main/java`, `src/test/java`, and `src/gametest/java` (`maxWarnings = 0`, `ignoreFailures = false`). Do not disable rules or set `ignoreFailures = true` to bypass failures—fix the underlying Java code instead. In particular, test classes must avoid wildcard imports (`AvoidStarImport`) and use camelCase method names without underscores (`MethodName`, e.g. `testEnumCodecRejectsOutOfRangeOrdinals`).
- **`build.gradle`**: Shared Stonecutter build script evaluated per version node. Defines the isolated `gametest` sourceSet, enables JUnit 5 + `neoForge.unitTest`, applies the built-in Gradle `checkstyle` plugin (`checkstyleMain`, `checkstyleTest`, `checkstyleGametest`), registers the cacheable, configuration-cache-safe `validateResourceJson` task wired into `check`, and registers `collectJar` wired into `build`.
- **`stonecutter.gradle`**: Root Stonecutter controller script declaring the active version (`stonecutter.active '1.21.1'`), wrapper configuration, and aggregate `chiseledCheck`/`chiseledBuild` tasks.
- **`.editorconfig`**: Defines UTF-8 encoding, LF line endings, trailing whitespace trimming, final newlines, 4-space indentation for `.java`/`.gradle`/`.xml`/`.yml`/`.yaml` files, and 2-space indentation for `.json` files.

## Build & Development Constraints

- Keep `org.gradle.configuration-cache=true` working cleanly across repeated `./gradlew chiseledCheck` and `./gradlew chiseledBuild` runs.
- Keep verification pure-JVM via Gradle—do not require external non-JVM runtimes for `./gradlew chiseledCheck`.
- Do not disable or bypass `generateModMetadata` (`build.gradle`); it expands mod metadata templates into `src/main/resources` inputs during the build.
- Keep shared production sources under `src/main/java` and `src/main/resources`, unit tests under `src/test/java`, GameTests under `src/gametest/java` and `src/gametest/resources`, and version-specific properties under `versions/<mc_version>/gradle.properties`.
