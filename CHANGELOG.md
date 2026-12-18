# Changelog

## 0.2.1-SNAPSHOT — 2026-12-18

- Started FestivalFlow as a separate Paper companion plugin to avoid collisions with the supplied legacy plugins.
- Added the host game-selection inventory and `/festivalflow` administration commands.
- Added Mafia queue/state integration and Mafia-to-Chase transition flow.
- Connected the selection menu to supplied resource-pack CustomModelData IDs 5104, 5101 and 5108.
- Added Java state-machine tests and GitHub Actions build workflow.
- Hardened transition against unrelated Chase queue entries and verifies legacy participant registration before starting.
- Fixed 1.21.1 resource-pack CustomModelData predicates and PAPER override order in resource pack v0.7.9.
- GitHub Actions run 24 completed successfully: Java 21 + Paper API 1.21.1 `gradle clean test build`; all 15 JUnit tests passed; `FestivalFlow-0.2.1-SNAPSHOT.jar` artifact uploaded and inspected (9 classes, Java 21 bytecode).

- Added supplemental reward and publication handling for the `puppet`, `candy`, `lantern`, and `fortune` manor stations (CustomModelData 5121–5124).
- Added config-editable Korean clue drafts, round-level duplicate prevention, inventory-full retry, and unit tests for catalog mappings.

- Corrected repeated mission-station assignment behavior: one clue reward per station per round, reserved for the first completer.
- Retained the first completer's station reservation when their inventory is full, avoiding duplicate reward delivery to a second player.
- Restored the existing hub and player-limit settings alongside the supplemental evidence settings.
- Added five round-ledger tests for shared station rewards, retry ownership, duplicate publication and round reset.

## Server package v1.2.8 — 2026-12-18

- Assembled a ready-to-extract Paper 1.21.1 build #133 server folder from the supplied v1.2.7 archive.
- Added FestivalFlow 0.2.1 as the seventh plugin without replacing the six legacy plugin JARs.
- Replaced the active client resource pack with v0.7.9 and retained v0.7.8 as a rollback copy.
- Added a preconfigured `plugins/FestivalFlow/config.yml`, Korean install notes, checksum manifest, and Windows SHA-256 verification script.
- Verified all five world folders (77 files), all six legacy plugins, and Paper build #133 were preserved byte-for-byte; server package static checks 32/32 passed.
- Left the resource-pack hosting URL blank; populated only its matching SHA-1. The original `eula=true` setting was preserved without changing it.
- The server was not started and no live multiplayer tests were performed.
