<!-- last updated: 2026-12-27 -- tracks the codebase; refresh (and bump the date) when the workflow/doc layout below changes. -->

# CLAUDE.md — instructions for Claude Code

This is the committed, pushable copy of the working instructions for this repo.
The detailed sources of truth (keep these authoritative; this file just points
to them and states the essentials):

- **`AGENTS.md`** (repo root) — arch itecture, runtime flows, project-specific patterns.
- **`.github/copilot-instructions.md`** — full working strategy.
- **`.llm/`** — agent/design docs.

## Stack (see `AGENTS.md` for detail)

- Minecraft `26.4.1`, Fabric (Loader `0.20.1`, API `0.170.1+26.4.1`, Loom `1.20.2`), Mojang mappings (never Yarn),
  Java 25. (Gradle wrapper `9.9.4` — Loom 1.20.2 needs Gradle ≥9.9.0.)
- Decompiled sources available as local, gitignored caches (pre-decompiled, NOT `genSources`):
    - `mc_decompiled/sources/26.4.1/client_src/` (CFR-decompiled MC 26.4.1, via `mc_decompiled/setup.sh`).
    - `fabric_decompiled/sources/0.170.1+26.4.1/` (fabric-api @ tag `0.170.1+26.4.1`, via
      `fabric_decompiled/setup.sh`).

## How to work here (essentials)

1. **Implement first** from prior knowledge + the local caches (`*_decompiled/.index/`,
   `*_decompiled/.knowledge/`). Do NOT browse decompiled sources up front by default.
2. **Verify by compiling:** `./gradlew build`. No need to verify GUI/runtime —
   the user provides screenshots/output when needed.
3. **Only inspect the decompiled `*_src/` (MC) or `src/` (Fabric) if it does not
   compile** or behavior is genuinely unclear. Up-front browsing is allowed for
   niche APIs, but not preferred.
4. **Cache as you go:** when you DO consult sources, record just-enough verified
   facts (plain text, terse) so the research isn't repeated:
    - MC/Fabric: `*_decompiled/.index/{version}/{fully.qualified.ClassName}.txt`
      (flat, no package dirs; version `26.4.1` for MC, `0.170.1+26.4.1` for
      Fabric) and `*_decompiled/.knowledge/{topic}.txt`. See each dir's `_GUIDE.txt`.
5. **Match Mojang mappings exactly**; never use Yarn names or mix namespaces;
   don't invent APIs — verify against the decompilation if unsure.

## Keep docs fresh

Every doc that tracks the codebase (`AGENTS.md`, this file, `.llm/**`,
`.github/copilot-instructions.md`) carries a date. When you change code
a doc describes, update the doc and bump its date in the same pass.
Park features as `DISABLED` with a date instead of deleting their docs.
