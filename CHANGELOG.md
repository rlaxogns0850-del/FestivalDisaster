# Changelog

## 0.2.1-SNAPSHOT — 2026-12-18

- Started FestivalFlow as a separate Paper companion plugin to avoid collisions with the supplied legacy plugins.
- Added the host game-selection inventory and `/festivalflow` administration commands.
- Added Mafia queue/state integration and Mafia-to-Chase transition flow.
- Connected the selection menu to supplied resource-pack CustomModelData IDs 5104, 5101 and 5108.
- Added Java state-machine tests and GitHub Actions build workflow.
- Hardened transition against unrelated Chase queue entries and verifies legacy participant registration before starting.
- Fixed 1.21.1 resource-pack CustomModelData predicates and PAPER override order in resource pack v0.7.9.
- GitHub Actions run 20 completed successfully: Java 21 + Paper API 1.21.1 `gradle clean test build`; all 10 JUnit tests passed; `FestivalFlow-0.2.0-SNAPSHOT.jar` artifact uploaded and inspected (8 classes, Java 21 bytecode).

- Added supplemental reward and publication handling for the `puppet`, `candy`, `lantern`, and `fortune` manor stations (CustomModelData 5121–5124).
- Added config-editable Korean clue drafts, round-level duplicate prevention, inventory-full retry, and unit tests for catalog mappings.

- Corrected repeated mission-station assignment behavior: one clue reward per station per round, reserved for the first completer.
- Retained the first completer's station reservation when their inventory is full, avoiding duplicate reward delivery to a second player.
- Restored the existing hub and player-limit settings alongside the supplemental evidence settings.
- Added five round-ledger tests for shared station rewards, retry ownership, duplicate publication and round reset.
