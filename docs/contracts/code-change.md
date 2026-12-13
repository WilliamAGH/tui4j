---
title: "Code change policy contract"
usage: "Use whenever creating/modifying files: where to put code, when to create new types, and how to preserve public API compatibility"
description: "Evergreen guide for change decisions (new file vs edit), repository structure, and library architecture; references global rules and `AGENTS.md`"
---

# Code Change Policy Contract

Extends global rules (`[CC0d]`, `[CC0g]`, `[CC0k]`, `[LC0a]`, `[RC0b]`) and `AGENTS.md` (`[FS1g]`, `[JD1]`, `DPR3`–`DPR11`).

## Non-negotiables (applies to every change)

- **Public API Stability**: 100% backward compatibility required; never remove or rename public methods (`AGENTS.md [FS1g]`).
- **Single Responsibility**: Each type and method has one reason to change (`[CC0k]`).
- **Existing Owner First**: Edit the closest existing owner when it shares the same responsibility; add a new file for a distinct concept (`[CC0d]`).
- **File Size Discipline**: Keep hand-written source files at or under 500 lines; when a file exceeds the limit, reduce by deleting dead or duplicated concepts rather than mechanically splitting responsibilities across sibling files (`[LC0a]`).
- **Minimal Dependencies**: Keep core library logic free of unnecessary external dependencies.

## Decision matrix: create new file vs edit existing

| Situation | Do | Do not |
|----------|---------|-------------|
| New library feature (new bubble, new utility) | Add a narrowly scoped type in the matching package (`[CC0d]`) | Append unrelated methods to an existing class (`[CC0k]`) |
| Bug fix (existing behavior wrong) | Edit the smallest owning type; add or update tests to lock behavior | Create a parallel or shadow implementation (`[RC0b]`) |
| Logic change in stable code | Extract or compose cleanly while preserving public API compatibility (`AGENTS.md [FS1g]`) | Add flags, shims, or compat workarounds to hide uncertainty (`[RC0b]`) |
| Touching a large or overloaded file | Delete dead/duplicate code first; extract a distinct concept only when it owns its own responsibility (`[LC0a]`, `[CC0d]`) | Mechanically split a file solely to satisfy a line count (`[LC0a]`) |

### When adding a method is allowed

Adding to an existing type is allowed when all are true:

- It shares the existing type's responsibility (`[CC0k]`).
- It preserves binary and source compatibility (`AGENTS.md [FS1g]`).
- It does not pull in a new dependency direction.

Otherwise, introduce a new type in the appropriate package.

## Create-new-type checklist (before you write code)

1. **Search and reuse first**: confirm a type or pattern does not already exist (`[CC0d]`).
2. **Pick the correct package**: match upstream Go structure when porting.
3. **Name by role**: use clear domain names without generic placeholders (`[CC0g]`).
4. **Keep the file focused**: stay at or under 500 lines (`[LC0a]`).
5. **Add or update tests**: cover observable public behavior.
6. **Verify**: run `./gradlew build`.

## Repository structure and naming

### Package structure

- `com.williamcallahan.tui4j.compat.**`: Ports of upstream Go libraries.
- `com.williamcallahan.tui4j.**`: Native extensions.

### Naming conventions

- Classes: `PascalCase`.
- Interfaces: `PascalCase`.
- Methods: `camelCase`.

## Verification

- Build and test: `./gradlew build`.
