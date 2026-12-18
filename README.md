# FestivalFlow

Minecraft Paper 1.21.1 / Java 21 extension plugin for the user-provided FestivalDisaster shared-lobby server.

FestivalFlow is deliberately a **companion plugin**. It does not replace `FestivalDisaster`, `FestivalChaseMode`, or `FestivalLobby`, and does not register their `/festival`, `/chase`, or `/hub` commands.

## Current milestone: integration controller 0.1.0-SNAPSHOT

Implemented:
- `/festivalflow menu` — OP game-selection inventory.
- `/festivalflow start mafia|chase|both` — starts the existing game plugin through its original commands.
- `/festivalflow status` and `/festivalflow stop`.
- Menu icons use the supplied resource-pack CustomModelData values 5104 (detective lens), 5101 (emergency bell), and 5108 (golden microphone).
- Reads the public `FestivalDisaster` GameManager queue/state/participant methods.
- In `both` mode, detects Mafia `ENDED`, retains the participant UUID snapshot, queues the same online players into Chase, and requests `/chase start`.
- Suppresses the automatic transition when `/festival stop` is manually executed.
- Detects Chase phases and marks the flow complete when Chase returns to `WAITING`.
- Checks for unrelated Chase queue entries before transition and verifies that the legacy plugin accepted joins before starting.
- Configurable shared-lobby auto-enrollment, min/max player limits, and Mafia-to-Chase delay.

Also included:
- Corrected resource pack v0.7.9 for Minecraft 1.21.1 is supplied separately. Its SHA-256 is recorded in `resourcepack/SHA256SUMS.txt`; the ZIP is not committed as a Git binary.
- Static integration audit of the supplied legacy plugin JARs.

Not included / not yet verified:
- The original FestivalDisaster and FestivalChaseMode full source code (not present in the supplied archive).
- Additional clue logic for CustomModelData 5121–5124. The supplied FestivalDisaster 0.9.8 binary exposed only 5113–5120 in the evidence mapping.
- Actual Paper server play test with 4–16 real players.
- Gradle/JUnit build in the local execution environment; Gradle and a cached Paper API were not available locally. GitHub Actions is configured to run the full build against Paper API.
- New mansion/city construction or world editing. Existing worlds are retained, not rebuilt.

## Install

1. Keep all six original server plugins and all supplied world folders unchanged.
2. Copy the built `FestivalFlow-0.1.0-SNAPSHOT.jar` into `plugins/`.
3. Restart the Paper 1.21.1 server.
4. As an OP in the shared lobby, run `/festivalflow menu`.
5. Set `auto-join-all-in-hub: false` in `plugins/FestivalFlow/config.yml` if players in the hub should not be auto-enrolled.
6. Replace the server resource pack with the separately supplied `FestivalDisaster-UI-ResourcePack-1.21.1-v0.7.9.zip`. Verify it against `resourcepack/SHA256SUMS.txt`, then update the server's resource-pack URL/hash settings as appropriate.

## Build

Requires JDK 21 and Gradle 8.10+:

```bash
gradle clean test build
```

The output JAR is written to `build/libs/`.

## Commands

- `/festivalflow menu`
- `/festivalflow start mafia`
- `/festivalflow start chase`
- `/festivalflow start both`
- `/festivalflow status`
- `/festivalflow stop`

## Project contents

- `src/` — FestivalFlow extension plugin source and pure flow-state tests.
- `resourcepack/README.md` and `resourcepack/SHA256SUMS.txt` — resource-pack version and checksum; download the ZIP separately.
- `docs/LEGACY_INTEGRATION_AUDIT_KO.md` — analysis of the supplied server files and integration constraints.

Server world data, user/player data, server runtime files, the binary resource-pack ZIP, and the complete 211 MB server archive are intentionally excluded from this source repository.
