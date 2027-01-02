# InfinityButtons-1.21 Contributor & Agent Guide

Guidelines for contributors and coding agents working on **InfinityButtons 1.21** (`TeR1R1/InfinityButtons-1.21`).

## Project Overview & Environment

- **Platform**: Stonecutter (`dev.kikugie.stonecutter` `0.9.8`, Groovy DSL) multi-version, multiloader (NeoForge & Fabric) project targeting Minecraft `1.21.1`, `1.21.4`, and `1.21.5` across 6 targets (`1.21.1-neoforge`, `1.21.1-fabric`, `1.21.4-neoforge`, `1.21.4-fabric`, `1.21.5-neoforge`, `1.21.5-fabric`) with `1.21.1-neoforge` as the `vcsVersion` / active target (`settings.gradle`, `stonecutter.gradle`, `build.gradle`, `gradle.properties`, `versions/<mc_version>-<loader>/gradle.properties`)
- **Targets**:
  - NeoForge (`net.neoforged.moddev` `2.0.144`): `1.21.1-neoforge` (NeoForge `21.1.248`), `1.21.4-neoforge` (NeoForge `21.4.161`), `1.21.5-neoforge` (NeoForge `21.5.101`)
  - Fabric (`fabric-loom` `1.15.5`): `1.21.1-fabric` (Fabric Loader `0.19.5`, Fabric API `0.116.4+1.21.1`), `1.21.4-fabric` (Fabric Loader `0.16.14`, Fabric API `0.119.4+1.21.4`), `1.21.5-fabric` (Fabric Loader `0.16.14`, Fabric API `0.128.2+1.21.5`)
- **Language / Runtime**: Java 21 (e.g., Eclipse Temurin 21, matching `java.toolchain.languageVersion = JavaLanguageVersion.of(21)` in `build.gradle`), UTF-8, LF line endings
- **Build Tool**: Gradle `9.2.1` via the checked-in Gradle wrapper (`./gradlew`, `gradle/wrapper/gradle-wrapper.properties`) with `org.gradle.caching=true` and `org.gradle.configuration-cache=true`

## Local Verification Commands

Run these commands from the repository root before opening or updating a pull request:

- **Full multi-target Gradle build** (compiles Java, runs `check` including JUnit 5 unit tests, Checkstyle, and JSON validation, packages versioned mod JARs, and collects them into `build/libs/`):
  ```bash
  ./gradlew chiseledBuild
  ```
- **CI parity build** (matches `.github/workflows/ci.yml` on ephemeral runners by disabling the Gradle daemon while keeping build and configuration caches enabled):
  ```bash
  ./gradlew chiseledBuild --no-daemon
  ```
- **Full multi-target verification suite** (compiles `main`, `test`, and `gametest` Java, runs JUnit 5 `test`, `checkstyleMain`, `checkstyleTest`, `checkstyleGametest`, and `validateResourceJson` across all 6 Stonecutter targets):
  ```bash
  ./gradlew chiseledCheck
  ```
- **Target-specific unit tests, static checks, and headless GameTests** (for `1.21.1-neoforge`, `1.21.1-fabric`, `1.21.4-neoforge`, `1.21.4-fabric`, `1.21.5-neoforge`, or `1.21.5-fabric`):
  ```bash
  ./gradlew :1.21.1-neoforge:test --no-daemon
  ./gradlew :1.21.1-fabric:test --no-daemon
  ./gradlew :1.21.1-neoforge:checkstyleMain :1.21.1-neoforge:checkstyleTest :1.21.1-neoforge:checkstyleGametest
  ./gradlew :1.21.1-fabric:checkstyleMain :1.21.1-fabric:checkstyleTest :1.21.1-fabric:checkstyleGametest
  ./gradlew :1.21.1-neoforge:validateResourceJson
  ./gradlew :1.21.1-fabric:validateResourceJson
  ./gradlew :1.21.1-neoforge:runGameTestServer --no-daemon
  ./gradlew :1.21.4-neoforge:runGameTestServer --no-daemon
  ./gradlew :1.21.5-neoforge:runGameTestServer --no-daemon
  ./gradlew :1.21.1-fabric:runGametest --no-daemon
  ./gradlew :1.21.4-fabric:runGametest --no-daemon
  ./gradlew :1.21.5-fabric:runGametest --no-daemon
  ```
- **Resource JSON & `.mcmeta` validation** (pure-JVM check included in `chiseledCheck` and `chiseledBuild`; validates `**/*.json` and `**/*.mcmeta` syntax and rejects duplicate object keys):
  ```bash
  ./gradlew :1.21.1-neoforge:validateResourceJson --no-daemon
  ```
- **Optional local GitHub Actions workflow linting** (runs `actionlint` against `.github/workflows/*.yml` and `*.yaml` if `actionlint` is installed locally; enforced strictly in CI by the `actionlint` job):
  ```bash
  actionlint
  ```
- **Opt-in multi-mod compatibility GameTests (NeoForge & Fabric targets)** (attaches optional third-party compat mod JARs strictly to `localRuntime` on NeoForge or `modLocalRuntime` on Fabric without affecting production JARs or published dependencies; use `-PcompatRuntimeTarget=<target1,target2>` to explicitly scope attachment to specific Stonecutter subprojects—when omitted, scope is automatically inferred from subproject prefixes in the requested Gradle task names, falling back to all subprojects for root aggregate tasks; use `-PcompatRuntimeGroup=<group>` with `utility`, `content-tech`, `content-world`, `content-decor`, or `content-adventure`, or `-PcompatRuntimeMods=<mod1,mod2>` to override the default `utility` group; the CI matrix in `.github/workflows/compat-test.yml` is dynamically derived from `versions/*/gradle.properties` via `.github/scripts/resolve_compat_matrix.py`):
  ```bash
  ./gradlew :1.21.1-neoforge:runGameTestServer -PcompatRuntime=true -PcompatRuntimeGroup=utility --no-daemon
  ./gradlew :1.21.1-fabric:runGametest -PcompatRuntime=true -PcompatRuntimeGroup=utility --no-daemon
  ./gradlew :1.21.4-neoforge:runGameTestServer -PcompatRuntime=true -PcompatRuntimeGroup=content-tech -PcompatRuntimeTarget=1.21.4-neoforge --no-daemon
  ./gradlew :1.21.4-fabric:runGametest -PcompatRuntime=true -PcompatRuntimeGroup=content-adventure -PcompatRuntimeTarget=1.21.4-fabric --no-daemon
  ./gradlew :1.21.5-neoforge:runGameTestServer -PcompatRuntime=true -PcompatRuntimeGroup=content-tech -PcompatRuntimeTarget=1.21.5-neoforge --no-daemon
  ./gradlew :1.21.5-fabric:runGametest -PcompatRuntime=true -PcompatRuntimeGroup=content-adventure -PcompatRuntimeTarget=1.21.5-fabric --no-daemon
  ./gradlew :1.21.5-fabric:runGametest -PcompatRuntime=true -PcompatRuntimeGroup=content-world -PcompatRuntimeTarget=1.21.5-fabric --no-daemon
  ./gradlew :1.21.1-neoforge:runGameTestServer -PcompatRuntime=true -PcompatRuntimeMods=jade,jei --no-daemon
  ./gradlew :1.21.1-fabric:runGametest -PcompatRuntime=true -PcompatRuntimeMods=jade,jei --no-daemon
  python3 .github/scripts/resolve_compat_matrix.py
  ```

## Source Layout & Build Output

- **Main mod sources**: `src/main/java` and `src/main/resources` (shared across Stonecutter targets with version/loader directives where needed).
- **JUnit 5 unit tests**: `src/test/java` (configured with JUnit Jupiter, explicit `junit-platform-launcher` for Gradle 9, `neoForge.unitTest` on NeoForge targets, and `fabric-loader-junit` on Fabric targets). Executed automatically during `./gradlew chiseledCheck` and `./gradlew chiseledBuild`.
- **Isolated GameTests**: `src/gametest/java` and `src/gametest/resources` (e.g. `data/infinitybuttons/structure/empty.nbt`). Compiled and Checkstyle-checked during `check` across all 6 targets, loaded in NeoForge `runGameTestServer` and Fabric `runGametest` (and in CI), and excluded from production mod JARs.
- **Target-specific properties**: `versions/<mc_version>-<loader>/gradle.properties`.
- Compiled versioned mod JARs are written to `versions/<mc_version>-<loader>/build/libs/` and collected into root `build/libs/` (e.g. `build/libs/infinitybuttons-<mod_version>-<mc_version>-<loader>.jar`). Production JARs must not contain `net/larsmans/infinitybuttons/gametest/` classes or test-only structures such as `data/infinitybuttons/structure/empty.nbt`.
- In CI (`.github/workflows/ci.yml`), verification runs across parallel jobs on pushes to `main`, pull requests targeting `main`, daily scheduled `main` runs (`cron: '0 4 * * *'`, refreshing `refs/heads/main` caches while pull requests remain read-only), and manual `workflow_dispatch`:
  - **Tiered Gradle & Minecraft toolchain caching**: All `gradle/actions/setup-gradle@v6` jobs across `ci.yml`, `compat-test.yml`, and `release.yml` exclude `caches/neoformruntime` and `caches/fabric-loom` via `gradle-home-cache-excludes` so heavy static Minecraft toolchain assets are not duplicated into per-commit `gradle-home-v2` archives. Instead, those two directories are cached separately under `mc-toolchain-${{ runner.os }}-<hashFiles(...)>` (keyed on `build.gradle`, `settings.gradle`, `stonecutter.gradle`, `gradle.properties`, `versions/*/gradle.properties`, and `gradle/wrapper/gradle-wrapper.properties`). Only `compile-and-unit` on non-`pull_request` events writes caches (`actions/cache@v5` and `cache-read-only: false`); PR runs, `gametest`, `compat-gametest`, and `release.yml` jobs restore read-only (`actions/cache/restore@v5` and `cache-read-only: true`).
  - `actionlint` installs a pinned, SHA-256-verified `rhysd/actionlint` release and lints `.github/workflows/*.yml` and `*.yaml` in strict mode with `contents: read` permissions.
  - `compile-and-unit` runs `./gradlew chiseledBuild --no-daemon`, uploads `build/libs/*.jar` as the `infinitybuttons-mod-jar` artifact on success, and always uploads `versions/*/build/test-results/**` and `versions/*/build/reports/checkstyle/**` as `ci-diagnostics-compile-and-unit` (all artifact upload steps enable `overwrite: true` so workflow re-runs do not hit 409 conflicts).
  - `gametest` runs a 6-target matrix (`fail-fast: false`) executing headless NeoForge `runGameTestServer --no-daemon` (`1.21.1-neoforge`, `1.21.4-neoforge`, `1.21.5-neoforge`) and headless Fabric `runGametest --no-daemon` (`1.21.1-fabric`, `1.21.4-fabric`, `1.21.5-fabric`), and always uploads per-target test results and run logs as `gametest-diagnostics-<target>`.
  - `cache-cleanup` runs only on `refs/heads/main` (`push`, `schedule`, or `workflow_dispatch`) after `compile-and-unit` succeeds, with isolated `permissions: { actions: write }` (leaving top-level workflow permissions at `contents: read` and never blocking the `build` gate). It uses `gh api` to remove legacy `gradle-home-v2|Linux-X64|gametest[` entries and retain only the latest 2 `gradle-home-v2|Linux-X64|compile-and-unit[` caches and latest 1 `mc-toolchain-` cache.
  - `build` is the final aggregator gate job (preserving the exact `build` status check required by the `main-ci` ruleset) that verifies `actionlint`, `compile-and-unit`, and `gametest` all succeeded.

## Quality Guardrails & Configuration Files

- **`config/checkstyle/checkstyle.xml`**: Strict Checkstyle rules enforced on `src/main/java`, `src/test/java`, and `src/gametest/java` (`maxWarnings = 0`, `ignoreFailures = false`). Do not disable rules or set `ignoreFailures = true` to bypass failures—fix the underlying Java code instead. In particular, test classes must avoid wildcard imports (`AvoidStarImport`) and use camelCase method names without underscores (`MethodName`, e.g. `testEnumCodecRejectsOutOfRangeOrdinals`).
- **`build.gradle`**: Shared Stonecutter build script evaluated per target node. Applies `net.neoforged.moddev` on NeoForge targets and `fabric-loom` on Fabric targets, defines the isolated `gametest` sourceSet (wired to `runGameTestServer` on NeoForge and `runGametest` on Fabric), enables JUnit 5 (`neoForge.unitTest` on NeoForge, `fabric-loader-junit` on Fabric), applies the built-in Gradle `checkstyle` plugin (`checkstyleMain`, `checkstyleTest`, `checkstyleGametest`), registers the cacheable, configuration-cache-safe `validateResourceJson` task wired into `check`, and registers `collectJar` wired into `build`.
- **`stonecutter.gradle`**: Root Stonecutter controller script declaring the active target (`stonecutter.active '1.21.1-neoforge'`), plugin versions (`net.neoforged.moddev` `2.0.144`, `fabric-loom` `1.15.5`), wrapper configuration, and aggregate `chiseledCheck`/`chiseledBuild` tasks.
- **`.editorconfig`**: Defines UTF-8 encoding, LF line endings, trailing whitespace trimming, final newlines, 4-space indentation for `.java`/`.gradle`/`.xml` files, and 2-space indentation for `.json`/`.yml`/`.yaml` files.

## Build & Development Constraints

- Keep `org.gradle.configuration-cache=true` working cleanly across repeated `./gradlew chiseledCheck` and `./gradlew chiseledBuild` runs.
- Keep verification pure-JVM via Gradle—do not require external non-JVM runtimes for `./gradlew chiseledCheck`.
- Do not disable or bypass `generateModMetadata` (`build.gradle`); it expands mod metadata templates into `src/main/resources` inputs during the build.
- Keep shared production sources under `src/main/java` and `src/main/resources`, unit tests under `src/test/java`, GameTests under `src/gametest/java` and `src/gametest/resources`, and target-specific properties under `versions/<mc_version>-<loader>/gradle.properties`.
