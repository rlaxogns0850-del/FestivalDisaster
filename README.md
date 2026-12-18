# FestivalFlow

Minecraft Paper 1.21.1 / Java 21 companion plugin for the user-provided FestivalDisaster shared-lobby server.

FestivalFlow does not replace `FestivalDisaster`, `FestivalChaseMode`, or `FestivalLobby`. It registers only `/festivalflow`, leaving `/festival`, `/chase`, and `/hub` to the original plugins.

## Integrated server bundle: v1.2.8

A full Paper 1.21.1 server folder was assembled from the supplied v1.2.7 server archive with FestivalFlow 0.2.1 and resource pack v0.7.9. The complete server ZIP is delivered separately; it is intentionally not committed here because it contains the user's world, operator and whitelist data. See [deployment/README_SERVER_PACKAGE_KO.md](deployment/README_SERVER_PACKAGE_KO.md).

Package checksum: SHA-256 `805672f0d599fa8be2bed79a14aeaf11ea8c0a8ab7ed3165d6b210675089226d` (220,764,827 bytes). See `deployment/SERVER_BUNDLE_HASHES.txt`.

Package verification:
- 32/32 static checks passed.
- 77 files across the five bundled world folders are byte-identical to the supplied archive.
- All six legacy plugin JARs and Paper build #133 are byte-identical to the original archive.
- FestivalFlow 0.2.1 is the seventh plugin; the resource pack is v0.7.9.
- The server's resource-pack URL remains blank until the owner supplies an HTTPS hosting URL. Its SHA-1 is prefilled.
- The original `eula=true` value is preserved, but the operator must personally review and accept the current Minecraft EULA before launch.
- The server process was not started; live multiplayer testing remains outstanding.

## Current milestone: 0.2.1-SNAPSHOT

Implemented:
- `/festivalflow menu` — OP game-selection inventory.
- `/festivalflow start mafia|chase|both`, `/festivalflow status`, and `/festivalflow stop`.
- Menu icons use the supplied resource-pack CustomModelData values 5104 (detective lens), 5101 (emergency bell), and 5108 (golden microphone).
- Reads the public `FestivalDisaster` GameManager queue/state/participant methods.
- In `both` mode, watches Mafia `ENDED`, snapshots participants, enrolls the same online players into Chase, confirms the legacy queue accepted them, and dispatches `/chase start`.
- Blocks automatic transition if the Mafia game was manually stopped or unrelated players are in the Chase queue.
- Configurable hub auto-enrollment, minimum/maximum participants, and Mafia-to-Chase delay.

## Supplemental manor evidence (added in 0.2.0; refined in 0.2.1)

The supplied server config already defines eight manor mission station keys. The original FestivalDisaster 0.9.8 evidence listener rewards only four (`market`, `workshop`, `haunted`, `tower`). FestivalFlow now adds the remaining four (`puppet`, `candy`, `lantern`, `fortune`) using the supplied resource-pack models 5121–5124. The legacy game assigns its eight station templates cyclically, so a station can go to more than one player in a round; FestivalFlow grants each station's clue to only the first participant who completes it. Their default Korean clue descriptions are newly authored drafts and can be changed in `plugins/FestivalFlow/config.yml`; they are not claimed to be original legacy text.

The extension checks the active round, player participation and mission completion, reserves a station clue for the first completer (retaining that reservation while their inventory is full), retries after space is cleared, prevents duplicate clue publication per round, and writes public clues into the existing GameManager evidence list. See `docs/EVIDENCE_EXPANSION_KO.md`.

The existing FestivalLobby portal pads are intentionally unchanged: the left disaster pad still runs `/festival join`, and the right chase pad still runs `/chase join`. The host's three-mode selection menu is opened separately with `/festivalflow menu` (OP only).

## Verification

- GitHub Actions run 24 (`7266a30`): **Gradle `clean test build` passed** on Java 21 against Paper API 1.21.1. The 0.2.1 plugin JAR artifact was uploaded, downloaded and inspected.
- Fifteen JUnit tests passed: seven flow-state tests, three clue catalog tests, and five round-ledger tests.
- The downloaded 0.2.1 JAR contains nine classes and Java 21 bytecode (class major 65); its embedded config retains the hub settings and all four new station mappings.
- Resource pack v0.7.9: ZIP integrity, all 59 JSON files, numeric/sorted 1.21.1 CustomModelData predicates, and model/texture/sound references passed validation.
- 46 existing PNG/OGG assets are byte-identical to v0.7.8.

Not yet verified:
- Installing the plugin into the actual supplied Paper server and running it with 4–16 live players.
- Actual in-game GUI/resource-pack appearance and end-to-end Mafia-to-Chase transition.
- The legacy core plugin source was not included in the provided archive; integration uses the supplied JARs and a version-specific read-only reflection check of `FestivalChaseMode 1.5.0` fields.
- The four new station rewards use a read-only/private reflection adapter to FestivalDisaster 0.9.8; live server behavior still needs in-game confirmation.
- Mansion/city world building or edits. Existing worlds are preserved and were not rebuilt.

## Install

1. Keep all six original server plugins and all world folders unchanged.
2. Back up the server, then copy `FestivalFlow-0.2.1-SNAPSHOT.jar` into `plugins/`.
3. Restart Paper 1.21.1.
4. As an OP in the shared lobby, run `/festivalflow menu`.
5. Review `plugins/FestivalFlow/config.yml`. Set `auto-join-all-in-hub: false` if hub spectators should not be auto-enrolled.
6. Use the separately provided `FestivalDisaster-UI-ResourcePack-1.21.1-v0.7.9.zip`; verify it against `resourcepack/SHA256SUMS.txt` and update the server resource-pack URL/hash settings.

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

## Deployment support

- `deployment/README_SERVER_PACKAGE_KO.md` — server bundle contents, install and resource-pack URL requirements.
- `deployment/CHECK_SERVER_FILES.ps1` / `4_VERIFY_SERVER_FILES.bat` — Windows SHA-256 verification for Paper, seven plugins and the resource pack.
- `deployment/RESOURCEPACK_HASHES.txt` — v0.7.9 hashes.

## Project contents

- `src/` — FestivalFlow source and flow-state tests.
- `resourcepack/` — v0.7.9 ZIP, version note, and SHA-256 checksum.
- `docs/LEGACY_INTEGRATION_AUDIT_KO.md` — analysis of the supplied server files and integration constraints.
- `tools/validate_resourcepack.py` — static resource-pack validator.

Server runtime files, player data, worlds, operator/ban lists, and the original server archive are excluded from this source repository.
