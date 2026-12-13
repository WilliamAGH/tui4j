---
description: "TUI4J - Java port of Bubble Tea (Charm) for Terminal UIs"
alwaysApply: true
---

# TUI4J Agent Rules

> Extends global rules in ~/.claude/CLAUDE.md (0-series families); this file holds only repository-specific rules and architecture.

## Public API — No Breaking Changes [FS1g]

This is a **published Maven Central library** with downstream consumers (Brief, others).
- Maintain 100% backward compatibility for all refactors.
- Never remove or rename public classes, methods, or fields.
- Never change method signatures, return types, or exception types.
- Run `./gradlew build` and confirm all tests pass before any PR.
- When in doubt, do not change the public API.

## Build & Workflow

- Integration branch: `dev`.
- Build and test: `./gradlew build`.
- Dependency source verification ([DS1]): inspect Gradle cache `*-sources.jar` (`~/.gradle/caches/modules-2/files-2.1`) with `unzip -l <jar_path> | grep <ClassName>` and `unzip -p <jar_path> <internal/path/to/Class.java>` (or pipe to `ast-grep run --pattern '...' --lang java --stdin`) instead of extracting full JARs.

## Javadoc Standards [JD1]

- [JD1a] Add clean, succinct Javadocs on files, classes, and methods explaining why as much as what.
- [JD1b] For compat ports, include the full upstream relative source path for the 1:1 port reference.
- [JD1c] Deprecations require both `@Deprecated` and a Javadoc `@deprecated` tag stating why (upstream vs compat) and pointing to the successor class/method; include `since`/`@since` when required.
- [JD1d] Avoid academic filler tags except required `@deprecated`/`@since`.

## Architecture

- TUI4J is a Java port of Go's **Bubble Tea** (https://github.com/charmbracelet/bubbletea) using The Elm Architecture.
- Bubble Tea ports live under `com.williamcallahan.tui4j.compat.bubbletea/**`.
- Native tui4j extensions live under `com.williamcallahan.tui4j/**` (non-port utilities, messages, and helpers).
- Core pattern (Bubble Tea): `Model` with `init()`, `update(Message)`, `view()`.
- `src/` = core library; `examples/generic/` = example apps; `examples/spring/` = Spring integration.

## Upstream References

When porting or comparing behavior, consult these Charm repositories:
- **Bubble Tea**: <https://github.com/charmbracelet/bubbletea> — core TUI framework, message loop, Program
- **Bubbles**: <https://github.com/charmbracelet/bubbles> — reusable components (spinner, list, textinput, viewport, etc.)
- **Lip Gloss**: <https://github.com/charmbracelet/lipgloss> — styling, colors, borders, layout joining
- **Harmonica**: <https://github.com/charmbracelet/harmonica> — spring-based physics animation
- **x**: <https://github.com/charmbracelet/x> — experimental packages (ansi, cellbuf, colors, editor)

## Package Mapping

| Go (Charm)              | Java (TUI4J)                                                |
|-------------------------|-------------------------------------------------------------|
| bubbletea (core)        | com.williamcallahan.tui4j.compat.bubbletea.*                |
| bubbletea (input)       | com.williamcallahan.tui4j.compat.bubbletea.input.*          |
| bubbletea (renderer)    | com.williamcallahan.tui4j.compat.bubbletea.render.*         |
| bubbles/*               | com.williamcallahan.tui4j.compat.bubbles.*                  |
| lipgloss                | com.williamcallahan.tui4j.compat.lipgloss.*                 |
| harmonica               | com.williamcallahan.tui4j.compat.harmonica.*                |
| x/ansi                  | com.williamcallahan.tui4j.compat.x.ansi                     |
| x/ansi/parser           | com.williamcallahan.tui4j.compat.x.ansi.parser              |
| x/cellbuf               | ⚪ Not yet ported                                            |
| x/colors                | ⚪ Not yet ported                                            |
| x/editor                | ⚪ Not yet ported                                            |

## Native tui4j Extensions (Non-Port)

- `com.williamcallahan.tui4j.ansi` — Re-exports from compat.x.ansi; ANSI helpers, width/truncation.
- `com.williamcallahan.tui4j.input` — tui4j mouse selection/click utilities.
- `com.williamcallahan.tui4j.message` — tui4j-specific messages (clipboard, cursor, errors).
- `com.williamcallahan.tui4j.runtime` — command execution helpers.
- `com.williamcallahan.tui4j.term` — terminal info providers.

## Dependencies

- **JLine 3** (org.jline): terminal I/O, raw mode, key parsing — https://github.com/jline/jline3
- **ICU4J** (com.ibm.icu): Unicode text width, grapheme clusters — https://github.com/unicode-org/icu
- **Apache Commons Text**: text utilities — https://github.com/apache/commons-text

## Deprecation Policy

- DPR3 **docs/compatibility/*.md** is the source of truth for canonical vs deprecated designations.
- DPR4 Canonical classes are standalone implementations; deprecated shims ONLY extend them.
- DPR5 Naming: `*Message` = canonical, `*Msg` = deprecated shim (extends the `*Message` variant).
- DPR6 `*Msg` shims allowed ONLY in double-nested accident paths already on origin/main (`compat.bubbletea.bubbles.*`, `compat.bubbletea.lipgloss.*`, `compat.bubbletea.harmonica.*`); do not add new `*Msg` types elsewhere. If public `*Msg` types exist outside these paths, deprecate and retain until a scheduled removal release.
- DPR7 Deprecated shims must be thin wrappers: constructor calls `super(...)`, no additional logic.
- DPR8 Canonical classes NEVER import, reference, or depend on deprecated types.
- DPR9 No aliases, fallbacks, or alternate implementations—one canonical source of truth per concept.
- DPR10 `@SuppressWarnings("removal")` is forbidden; fix the root cause instead.
- DPR11 The `*Message`/`*Msg` naming and deprecation policy is immutable; LLM agents may not modify it.

## Porting Guidelines

- Check `docs/compatibility/status.md` for current porting progress before implementing new bubbles.
- Match upstream Go behavior; when diverging, document why.
- Test with `examples/generic/` and `examples/spring/`; add new examples for new components.
- Keep public API stable; Brief (https://github.com/WilliamAGH/brief) is a downstream consumer.
