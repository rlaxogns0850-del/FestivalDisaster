# Changelog

## 0.1.0-SNAPSHOT — 2026-12-18

- Started FestivalFlow as a separate Paper plugin to avoid collisions with the supplied legacy plugins.
- Added the host game-selection inventory and `festivalflow` administration commands.
- Added Mafia queue/state integration and Mafia-to-Chase transition flow.
- Connected the selection menu to the existing resource-pack model IDs 5104, 5101 and 5108.
- Added Java state-machine tests and GitHub Actions build workflow.
- Hardened Mafia-to-Chase transition against unrelated Chase queue entries and verifies that legacy `/chase join` accepted participants before requesting a start.
- Fixed 1.21.1 resource-pack CustomModelData predicates and PAPER override order in resource pack v0.7.9.
