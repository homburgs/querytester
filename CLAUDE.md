# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Overview

QueryTester ("nscale Query Tester") is a standalone Java Swing desktop application for connecting to the
**nscale Application Layer** (Ceyoniq Technology) and running NQL (nscale Query Language) queries against repository,
masterdata, and principal data. Results render in an editable table. Pure Java 21 (no Kotlin), Swing UI with the
FlatLaf look & feel. It was formerly an IntelliJ plugin (still on `develop`/`master`); this branch has no IntelliJ
platform dependency.

## Build & Run

```bash
./gradlew build                 # compile + assemble
./gradlew run                   # launch the app from Gradle
./gradlew installDist           # plain distribution (needs installed Java 21) in build/install/QueryTester
./gradlew jpackageImage         # self-contained app image incl. jlink runtime in build/jpackage/QueryTester
./gradlew packageDistributions  # build/distributions: QueryTester-<version>-nojre.zip / -jre.zip / -all.jar
./gradlew fatJar                # only the fat jar + start scripts from src/fatjar (needs installed Java 21)
```

`jpackageImage` = `installDist` + `jlinkRuntime` (minimal runtime, module list `jlinkModules` in `build.gradle`,
determined via `jdeps --print-module-deps`; extend it when a new dependency needs another JDK module) + `jpackage
--type app-image`. The result runs on machines without Java.

`packageDistributions` = `distZip` (classifier `nojre`) + `jreZip`: start scripts and `lib/` from `installDist` plus
the jlink runtime as `runtime/`; the start scripts are patched to set `JAVA_HOME` to `runtime/` (fails the build if
the Gradle start script template changes). No `.exe` launcher.

There are no tests in this repo (`src/test` does not exist). Verify changes via `./gradlew run`.

Key version knobs live in `gradle.properties`: `pluginVersion` (app version), `javaSourceVersion`/`javaTargetVersion`
(21).

### Required credentials

The nscale connector (`com.ceyoniq.nscale.applicationlayer:al-advanced-connector`) is pulled from a private Maven repo
configured in `settings.gradle` (Gradle Repository Manager plugin); without the repo credentials the build cannot
resolve dependencies. The plugin reads them from Gradle properties `repository_manager_repo_<id>_url|token_name|
token_value`; CI (`.github/workflows/build.yml`) passes them via `-P` from the secret `CEYONIQ_GITLAB_TOKEN`.

## Architecture

All code is under `com.hsofttec.querytester`. The UI is Swing assembled in Java (no GUI-designer forms).

### Entry point and UI tree

- `QueryTesterApp` — `main()`: sets up FlatLaf, creates the `JFrame` with the root `QueryTester` panel and a status bar
  (used by `ui.Notifier.information`), saves settings on shutdown.
- `QueryTester` (`JPanel`) — owns the vertical toolbar and a `QueryTabbedPane`. Central hub: subscribes to all event-bus
  topics and translates UI state into a `NscaleQueryInformation` before dispatching query execution.
- `QueryTabbedPane` → `QueryTab` — each tab is an independent query context. A `QueryTab` wires together four
  sub-panels: `QueryTextboxPanel` (NQL editor), `QuerySettingsPanel` (connection + history), `QueryOptionsTabbedPane`
  (Repository / Masterdata / Principals / BPNM / Workflow modes and their options), and `QueryResultTablePanel` (the
  result `NscaleTable`). Queries run in a `SwingWorker` behind a modal progress dialog.
- Dialogs extend `ui.dialog.BaseDialog` (OK/Cancel, `createCenterPanel()`, `doValidate()` → `ValidationInfo`,
  `showAndGet()`). Settings: `ui.AppSettingsDialog`.

### Event bus (decoupling mechanism)

Components do **not** call each other directly. They communicate through `utils.EventBus`
(`AppContext.eventBus()`): `subscribe(XNotifier.class, listener)` / `publisher(XNotifier.class).method(...)`,
synchronous on the calling thread. Topics are the notifier interfaces in `ui/notifiers/`. Typical flow: a UI action
publishes `PrepareQueryExecutionNotifier` → `QueryTester` gathers state and publishes `StartQueryExecutionNotifier` →
the active `QueryTab` runs the query. Other topics:
`CheckServerConnectionNotifier`, `ConnectionsModifiedNotifier`, `DocumentAreaChangedNotifier`,
`RootResourceIdChangedNotifier`, `FontSettingsChangedNotifier`. When adding cross-component behavior, prefer
adding/using a notifier over direct references.

### Services

- `ConnectionService` — singleton (`getInstance()`), owns the single nscale `Session`. All calls into the nscale SDK
  (login, lock/unlock, create folder/document, fetch resources, objectclass config) go through here.
- `QueryService` — `AppContext.queryService()`; executes the actual NQL search per `QueryMode`/`QueryType` and converts
  nscale `ResultTable`s into `commons-beanutils` `DynaBean`/`BasicDynaClass` rows wrapped in `NscaleResult`.
  `prepareQuery()` auto-injects `paging(...)` and `count` into the NQL.
- `HistoryService` — singleton (`getInstance()`); query history, saved on each add; notifies
  `HistoryModifiedEventListener`s.
- `SettingsService` — static `getSettings()` / `save()`; global settings (`SettingsState`: max result size, history
  size, fonts, column visibility).
- `ConnectionSettingsService` — singleton (`getSettings()`, `save()`); list of configured connections.

Persistence: `utils.JsonStore` (Jackson) reads/writes the state classes in `states/` as JSON files in
`%APPDATA%\QueryTester` (`~/.querytester` elsewhere): `querytester-settings.json`, `querytester-connections.json`,
`querytester-history.json`, `querytester-window.json` (`WindowStateService`: main window bounds + splitter
proportions; split panes use `ui.components.PersistentSplitPane` with a proportion key). Connection passwords are
persisted encrypted via `utils.PasswordProtector` (Windows DPAPI through JNA,
`dpapi:` prefix; plain text on non-Windows); in memory `ConnectionSettings.getPassword()` is plain text.

### Query model

`NscaleQueryInformation` (in `models/`) is the value object carrying everything needed to run one query: connection,
document area, `QueryMode` (REPOSITORY / MASTERDATA / PRINCIPALS / BPNM / WORKFLOW), `QueryType` (DEFAULT / AGGREGATE /
VERSION / AGGREGATE_AND_VERSION), NQL text, root resource, masterdata scope. `QueryService.proccessQuery` branches on
mode; only REPOSITORY, MASTERDATA, and PRINCIPALS are implemented.

Result rows are dynamic: columns come from the nscale `ResultTable` at runtime, so rows are
`DynaBean`s and the table uses `DynaClassTableModel`. Fixed synthetic columns (line no, key, locked) are defined via
`QueryTesterConstants.DBEAN_PROPERTY_NAME_*`.

### NQL editor

`NqlQueryTextbox` is an RSyntaxTextArea (SQL highlighting, Ctrl+Enter executes). `NqlCompletionProvider` (fifesoft
AutoComplete) supplies completions from `NqlLiterals.LITERALS` plus the indexing property names fetched live from the
nscale session when the document area changes.

### Icons

SVGs in `src/main/resources/icons/`, exposed as `icons.PluginIcons` constants (`FlatSVGIcon`).

## Conventions

- Lombok is used (`@Getter`/`@Setter`); it is `compileOnly` + `annotationProcessor`.
- The MIT license header block is present at the top of every source file — keep it when creating new files.
- `CHANGELOG.md` follows Keep-a-Changelog. Add entries under `[Unreleased]`.
