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

## Resuming work

Do not copy these files back into a Gradle source set as-is. Revisit the implementation, restore only the required pieces, then compile and test in-game before enabling either integration in a release.
