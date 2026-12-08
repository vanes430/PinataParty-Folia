# PinataParty — Folia Patched

![Java 25](https://img.shields.io/badge/Java-25-orange)
![PinataParty 2.71.0](https://img.shields.io/badge/PinataParty-2.71.0-green)
![Server: Canvas / Folia](https://img.shields.io/badge/Server-Canvas%20%7C%20Folia-blue)

Folia-compatibility patch layer for the PinataParty plugin. Decompiles the original JAR, applies Folia scheduler migration patches (the shaded FoliaLib and bStats copies are removed entirely; scheduling is direct Folia API via helpers on the main class), and repackages as a fat JAR.

Base: **PinataParty 2.71.0**
Patches: **see `patches/` (one per patched class)**

## Requirements

JDK 25 (`java` on PATH or `JAVA_HOME`), `git`, `bash`, `curl`, `unzip`, and network access (Maven + latest Vineflower).

## How it works

```
libs/pinataparty/PinataParty-<VER>.jar
        │  decompile (latest Vineflower)     work/decompiled/  (read-only)
        │  apply patches/*.patch      work/patched/     (hand-edit here)
        ▼  compile patched classes only (Canvas API, via Maven)
2-layer JAR:  original classes  →  patched classes override
              (patched/removed paths excluded)
```

The daily cycle is: edit `work/patched/` → `generate_patches.sh` → `./gradlew clean build`.

## Quick Start

```bash
cp /path/to/PinataParty-<VERSION>.jar libs/pinataparty/
bash tools/scripts/decompile_src.sh
bash tools/scripts/apply_patches.sh
./gradlew clean build
# → build/libs/PinataParty-<VERSION>-folia-patched.jar
```

Agent rules live in [`AGENTS.md`](AGENTS.md). Changes are tracked in [`CHANGELOG.md`](CHANGELOG.md).
