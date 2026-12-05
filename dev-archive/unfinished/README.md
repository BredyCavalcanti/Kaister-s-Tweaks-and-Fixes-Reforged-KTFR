# Archived unfinished integrations

This directory is a source-preservation archive only.

Everything here is deliberately outside `src/main` and `neoforge/src/main`, so Gradle does not compile it and it is not included in KTFR release JARs. The archived integrations are not active, supported, or confirmed working.

## FTBQLang + FTB Library — NeoForge 1.21.1

- Original branch: `compat/ftbqlang-ftblibrary-modal-panels`
- Snapshot commit: `a867308a3a5aaf27f285e47ed898e93da0664de7`
- Status: incomplete. The last test still showed FTBQLang's obsolete `BaseScreen#draw` mixin failing during Mixin application.
- Archive: `ftbqlang-neoforge-1.21.1/`
- Preserved: compatibility plugin and mixin error handler, replacement mixin, reflective bridge, and mixin configuration snapshot.

## Wings + Epic Fight — Forge 1.20.1

- Original branch: `fix/combined-runtime-compat`
- Snapshot commit: `cba778fa2532812bcaa2082b1a2440278becc415`
- Status: adapted and compiled, but not confirmed in-game. Treat as unfinished.
- Archive: `wings-epicfight-forge-1.20.1/`
- Preserved: animation registration, bootstrap, motion handler, living motions, player patch mixin, compatibility plugin and mixin configuration snapshots, animation assets, and the upstream MIT license notice.

## Reliquified + Relics — NeoForge 1.21.1

- Original branch: `compat/reliquified-relics-0.12.13`
- Snapshot commit: `286e3983d4e6987be72b6b9d4d11e0f587c1d3c2`
- Status: not implemented. The branch only prepared a compile-only dependency on the current Relics API; no compatibility bridge or runtime fix was written or validated.
- Draft PR: [#3](https://github.com/BredyCavalcanti/Kaister-s-Tweaks-and-Fixes-Reforged-KTFR/pull/3)
- This record preserves the investigation reference; the original branch remains available.

## Spore:SRP! + Torchmaster spawn compatibility — NeoForge 1.21.1

- Original branches: `fix/sporesrp-megatorch-spawn-check` and `fix/sporesrp-megatorch-spawn-check-clean`
- Implementation commit: `e035ff945007ae6a9fa6ba9ba844de591e55f5c5`
- Status: implemented but not tested in-game. Frozen and excluded from the active source set and release JARs until validated.
- Purpose: makes Spore:SRP! natural spawn-placement approvals respect Torchmaster's configured entity filter and blocking-light radius.
- Archive: `spore-torchmaster-spawn-compat/`
- The mixin was removed from the active `main` source/configuration previously; this archive preserves the untested implementation only.

## Resuming work

Do not copy these files back into a Gradle source set as-is. Revisit each implementation, restore only the required pieces, then compile and test in-game before enabling any integration in a release.
