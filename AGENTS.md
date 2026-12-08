# AGENTS.md

Agent instructions for this repo. This file only carries the hard rules an agent must not break.

Folia/Canvas compatibility patch layer for PinataParty. **Base:** PinataParty 2.71.0 (`libs/pinataparty/`, exactly one jar).

## Hard rules

- Edit only `work/patched/`. Never edit `work/decompiled/` (read-only) or `patches/*.patch` directly — regenerate with `tools/scripts/generate_patches.sh`.
- Patched code: Folia schedulers only, called **directly** at the call site (`Bukkit.getGlobalRegionScheduler()`, `getRegionScheduler()`, `getAsyncScheduler()`, entity `getScheduler()`) — call them directly at each call site (repetition is fine; no helper indirection). No FoliaLib anywhere (shaded copies are excluded from the jar via `removed-classes.txt`), no `Bukkit.getScheduler()` / `BukkitRunnable`, no new scheduler wrapper class.
- bStats is removed (shaded copy excluded; `Metrics` is never started — the bundled copy schedules through the Bukkit scheduler, which throws on Folia). The update checker is not scheduled.
- Any line added or modified in a patch must be cleaned of obfuscated identifiers: no `var1`/`var2x`/`nullxx` names on touched lines — rename those variables (within their method scope) to meaningful names. Lines you do not touch keep their decompiled names; do not rename wholesale. Strip leftover Lombok annotations (`@Generated`) when touching a file.
- Patch files are generated outputs — never hand-edit them. Headers (minimal `Subject:` + why/what) come from the `patches/meta.toml` mapping (target path → subject/body), composed by the generator (auto-sorted by depth+path and pruned on every generation). Patch numbering is deterministic from scratch on every regeneration (sequential by directory depth, then lexicographic target path; `patches/` is a pure output — delete and regenerate to reproduce it). Reference patches by target path/class, not number alone.
- Dependencies via Maven in `build.gradle.kts`; the proprietary PinataParty jar lives in `libs/pinataparty/` (exactly one, or build/decompile fail). If a dependency has no usable Maven artifact, take the direct jar from Modrinth or the plugin's official GitHub releases and vendor it under `libs/<plugin>/` as compile-only (e.g. `libs/votifier/NuVotifier-2.7.3.jar`).
- Shell scripts: `set -euo pipefail`, paths resolved from `$SCRIPT_DIR`, no hardcoded absolute paths.
- Java 25 toolchain (dev machine: GraalVM at `/opt/graalvm-25`; Gradle auto-download disabled in `~/.gradle/gradle.properties`).

## Commands

```bash
bash tools/scripts/decompile_src.sh            # PinataParty jar → work/decompiled/ (latest Vineflower)
bash tools/scripts/apply_patches.sh            # work/decompiled → work/patched + apply patches (non-zero exit on any FAIL)
bash tools/scripts/generate_patches.sh         # regenerate patches/ (headers from patches/meta.toml, numbering by depth+path)
bash tools/scripts/generate_patches.sh <path>  # single-file diff to stdout
./gradlew clean build                          # → build/libs/PinataParty-<VER>-folia-patched.jar
```

## Pointers

- `work/decompiled/`, `work/patched/`, `build/` are gitignored and regenerable — never commit them.
- Removed classes (FoliaLib, bStats, dissolved `SchedulerHelper`) are inventoried in `removed-classes.txt`.
