# InfinityButtons-1.21 Contributor & Agent Guide

## Project Overview

- **Platform**: Minecraft 1.21.1 / NeoForge (`build.gradle`, `gradle.properties`)
- **Language / Runtime**: Java 21, UTF-8, LF line endings
- **Build Tool**: Gradle 9.2.1 (`gradle/wrapper/gradle-wrapper.properties`) with `org.gradle.caching=true` and `org.gradle.configuration-cache=true`

## Local Verification Commands

Run these commands from the repository root before opening or updating a pull request:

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

## Quality Guardrails & Configuration Files

- **`config/checkstyle/checkstyle.xml`**: Strict Checkstyle rules enforced on `src/main/java` (`maxWarnings = 0`, `ignoreFailures = false`). Do not disable rules or set `ignoreFailures = true` to bypass failures—fix the underlying Java code instead.
- **`build.gradle`**: Applies the built-in Gradle `checkstyle` plugin, registers the cacheable, configuration-cache-safe `validateResourceJson` task, and wires it into the `check` lifecycle task.
- **`.editorconfig`**: Defines UTF-8 encoding, LF line endings, trailing whitespace trimming, final newlines, 4-space indentation for `.java`/`.gradle` files, and 2-space indentation for `.json` files.

## Development Constraints

- Keep `org.gradle.configuration-cache=true` working cleanly across repeated `./gradlew check` runs.
- Keep verification pure-JVM via Gradle—do not require external non-JVM runtimes for `./gradlew check`.
