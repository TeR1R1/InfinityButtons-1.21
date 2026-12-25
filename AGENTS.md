# InfinityButtons-1.21 Contributor & Agent Guide

Guidelines for contributors and coding agents working on **InfinityButtons 1.21.1** (`TeR1R1/InfinityButtons-1.21`).

## Project Overview & Environment

- **Platform**: Minecraft `1.21.1` / NeoForge `21.1.248` (`net.neoforged.moddev` `2.0.144`, `build.gradle`, `gradle.properties`)
- **Language / Runtime**: Java 21 (e.g., Eclipse Temurin 21, matching `java.toolchain.languageVersion = JavaLanguageVersion.of(21)` in `build.gradle`), UTF-8, LF line endings
- **Build Tool**: Gradle `9.2.1` via the checked-in Gradle wrapper (`./gradlew`, `gradle/wrapper/gradle-wrapper.properties`) with `org.gradle.caching=true` and `org.gradle.configuration-cache=true`

## Local Verification Commands

Run these commands from the repository root before opening or updating a pull request:

- **Full Gradle build** (compiles Java, runs `check`, and packages mod JARs):
  ```bash
  ./gradlew build
  ```
- **CI parity build** (matches `.github/workflows/ci.yml` on ephemeral runners by disabling the Gradle daemon while keeping build and configuration caches enabled):
  ```bash
  ./gradlew build --no-daemon
  ```
- **Full verification suite** (compiles Java, runs Checkstyle, and validates all resource JSON files):
  ```bash
  ./gradlew check
  ```
- **Java static style & hygiene check** (Checkstyle on `src/main/java`):
  ```bash
  ./gradlew checkstyleMain
  ```
- **Resource JSON syntax validation** (parses all `.json` files under `src/main/resources` and `src/generated/resources`, excluding `**/.cache/**`):
  ```bash
  ./gradlew validateResourceJson
  ```

## Build Output

- Compiled mod JARs are written to `build/libs/` (matching `README.md`), e.g. `build/libs/*.jar`.
- In CI (`.github/workflows/ci.yml`), `build/libs/*.jar` is uploaded as the `infinitybuttons-mod-jar` workflow artifact.

## Quality Guardrails & Configuration Files

- **`config/checkstyle/checkstyle.xml`**: Strict Checkstyle rules enforced on `src/main/java` (`maxWarnings = 0`, `ignoreFailures = false`). Do not disable rules or set `ignoreFailures = true` to bypass failures—fix the underlying Java code instead.
- **`build.gradle`**: Applies the built-in Gradle `checkstyle` plugin, registers the cacheable, configuration-cache-safe `validateResourceJson` task, and wires it into the `check` lifecycle task.
- **`.editorconfig`**: Defines UTF-8 encoding, LF line endings, trailing whitespace trimming, final newlines, 4-space indentation for `.java`/`.gradle`/`.xml`/`.yml`/`.yaml` files, and 2-space indentation for `.json` files.

## Build & Development Constraints

- Keep `org.gradle.configuration-cache=true` working cleanly across repeated `./gradlew check` and `./gradlew build` runs.
- Keep verification pure-JVM via Gradle—do not require external non-JVM runtimes for `./gradlew check`.
- Do not disable or bypass `generateModMetadata` (`build.gradle`); it expands mod metadata templates into `src/main/resources` inputs during the build.
- Do not run `runGameTestServer` unless gametests are added to the repository, as NeoForge's `gameTestServer` crashes when zero gametests are registered.
