<!-- last updated: 2026-12-27 -->

* **Minecraft Version:** 26.4.1
* **Mod Loader:** Fabric (Loader `0.20.1`, API `0.170.1+26.4.1`, Loom `1.20.2`)
* **Mappings:** Mojang mappings (never Yarn)
* **Java:** 25

## Working Strategy (implement first, verify by compiling)

Do **not** browse the decompiled sources up front by default. Instead:

1. **Implement first** using prior knowledge plus anything already captured in
   the local index/knowledge files (see below).
2. **Check for compile errors:** run the Gradle build (`./gradlew build`).
3. **Only if it does not compile** (or behavior is genuinely unclear), inspect
   the decompiled sources to find the exact Mojang-mapped API.
4. **You do not need to verify the GUI or runtime behavior** — just make sure the
   code compiles. The user will provide screenshots/output when needed.

This is a preference, not a hard rule: you *may* browse the decompilation up
front for niche/unfamiliar APIs, but don't prefer it — keep that for cases where
guessing is clearly unsafe.

## Decompiled Source Code Availability

Full decompiled sources are provided locally and remain the authoritative source
of truth **when you do consult them**:

* `mc_decompiled/sources/26.4.1/client_src/` → Decompiled Minecraft 26.4.1
  source (Mojang mappings), pre-decompiled with CFR. These sources are a local,
  gitignored cache — fetch them via `mc_decompiled/setup.sh` (or copy the
  Loom-mapped source jars with `mc_decompiled/setup.sh --gradle-cache`). They
  are NOT produced by `./gradlew genSources`.
* `fabric_decompiled/sources/0.170.1+26.4.1/` → Fabric API source, a local,
  gitignored clone of <https://github.com/FabricMC/fabric-api.git> pinned to tag
  `0.170.1+26.4.1`. Fetch/update it via `fabric_decompiled/setup.sh`.

## Index & Knowledge Caches (record as you go)

Whenever you DO refer to the decompilation, record **just enough** information so
the same research never has to be repeated. Persisted in plain text files:

* **Class index:** `*_decompiled/.index/{version}/{fully.qualified.ClassName}.txt`
    - One flat file per inspected class, named by its fully-qualified class name
      (no package subdirectories under the version segment).
    - `{version}` is `26.4.1` for Minecraft, `0.170.1+26.4.1` for Fabric.
    - Record only verified facts: FQ class name, the exact Mojang method/field
      signatures you used, and a one-line behavior note when non-obvious.
* **Cross-cutting knowledge:** `*_decompiled/.knowledge/{topic}.txt`
    - For findings not tied to a single class (rendering pipeline, codecs, mixin
      patterns, version quirks). One topic per file.

Rules for these files: add a line only after verifying it in the source; keep
entries terse; **plain text only, not markdown**. See each directory's
`_GUIDE.txt` for the exact convention.

## Repo Docs, Indexes & Doc Maintenance

Where docs live (don't scatter new instruction files in the repo root):

* **This file** (`.github/copilot-instructions.md`) — working strategy. Stays in `.github`.
* **`AGENTS.md`** (repo root) — architecture/flows guide. Stays at root (auto-discovered convention).
* **`.llm/`** — other agent/design docs. New instruction-style docs go under an appropriately-named `.llm/<name>/`
  subdir.

**Keep docs from going stale:** every doc that tracks the codebase (`AGENTS.md`,
`.llm/**`, entries, and this file) carries a date. When you change
code that a doc describes, update the doc and bump its date in the same pass.
Mark parked features `DISABLED` with a date rather than deleting their docs.

## Code Expectations

* Match method names and signatures exactly to Mojang mappings.
* Do not mix mapping namespaces; never use Yarn names.
* Do not invent method names, fields, or classes; do not infer behavior from
  outdated docs or online examples — verify against the decompilation if unsure.
* Prefer reusing facts already captured in `.knowledge` over re-reading.
