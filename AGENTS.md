# InfinityButtons-1.21 Contributor & Agent Guide

Guidelines for contributors and coding agents working on **InfinityButtons 1.21.1** (`TeR1R1/InfinityButtons-1.21`).

## Project Overview & Environment

- **Platform**: Stonecutter (`dev.kikugie.stonecutter` `0.9.8`, Groovy DSL) multi-version NeoForge project with `1.21.1` as the initial `vcsVersion` / active version (`settings.gradle`, `stonecutter.gradle`, `build.gradle`, `gradle.properties`, `versions/1.21.1/gradle.properties`)
- **Initial Target**: Minecraft `1.21.1` / NeoForge `21.1.248` (`net.neoforged.moddev` `2.0.144`)
- **Language / Runtime**: Java 21 (e.g., Eclipse Temurin 21, matching `java.toolchain.languageVersion = JavaLanguageVersion.of(21)` in `build.gradle`), UTF-8, LF line endings
- **Build Tool**: Gradle `9.2.1` via the checked-in Gradle wrapper (`./gradlew`, `gradle/wrapper/gradle-wrapper.properties`) with `org.gradle.caching=true` and `org.gradle.configuration-cache=true`

## Local Verification Commands

Run these commands from the repository root before opening or updating a pull request:

- **Full multi-version Gradle build** (compiles Java, runs `check`, packages versioned mod JARs, and collects them into `build/libs/`):
  ```bash
  ./gradlew chiseledBuild
  ```
- **CI parity build** (matches `.github/workflows/ci.yml` on ephemeral runners by disabling the Gradle daemon while keeping build and configuration caches enabled):
  ```bash
  ./gradlew chiseledBuild --no-daemon
  ```
- **Full multi-version verification suite** (compiles Java, runs Checkstyle, and validates all resource JSON files across all Stonecutter versions):
  ```bash
  ./gradlew chiseledCheck
  ```
- **Version-specific checks and GameTests** (e.g. for `1.21.1`):
  ```bash
  ./gradlew :1.21.1:checkstyleMain
  ./gradlew :1.21.1:validateResourceJson
  ./gradlew :1.21.1:runGameTestServer --no-daemon
  ```

## Build Output

- Compiled versioned mod JARs are written to `versions/<mc_version>/build/libs/` and collected into root `build/libs/` (e.g. `build/libs/infinitybuttons-<mod_version>-<mc_version>.jar`).
- In CI (`.github/workflows/ci.yml`), `build/libs/*.jar` is uploaded as the `infinitybuttons-mod-jar` workflow artifact.

## Quality Guardrails & Configuration Files

- **`config/checkstyle/checkstyle.xml`**: Strict Checkstyle rules enforced on `src/main/java` (`maxWarnings = 0`, `ignoreFailures = false`). Do not disable rules or set `ignoreFailures = true` to bypass failures—fix the underlying Java code instead.
- **`build.gradle`**: Shared Stonecutter build script evaluated per version node. Applies the built-in Gradle `checkstyle` plugin, registers the cacheable, configuration-cache-safe `validateResourceJson` task wired into `check`, and registers `collectJar` wired into `build`.
- **`stonecutter.gradle`**: Root Stonecutter controller script declaring the active version (`stonecutter.active '1.21.1'`), wrapper configuration, and aggregate `chiseledCheck`/`chiseledBuild` tasks.
- **`.editorconfig`**: Defines UTF-8 encoding, LF line endings, trailing whitespace trimming, final newlines, 4-space indentation for `.java`/`.gradle`/`.xml`/`.yml`/`.yaml` files, and 2-space indentation for `.json` files.

## Build & Development Constraints

- Keep `org.gradle.configuration-cache=true` working cleanly across repeated `./gradlew chiseledCheck` and `./gradlew chiseledBuild` runs.
- Keep verification pure-JVM via Gradle—do not require external non-JVM runtimes for `./gradlew chiseledCheck`.
- Do not disable or bypass `generateModMetadata` (`build.gradle`); it expands mod metadata templates into `src/main/resources` inputs during the build.
- Keep shared sources under `src/main/java` and `src/main/resources` and version-specific properties under `versions/<mc_version>/gradle.properties`.
