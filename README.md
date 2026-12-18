# FestivalFlow

Minecraft Paper 1.21.1 / Java 21 companion plugin for the user-provided FestivalDisaster shared-lobby server.

FestivalFlow does not replace `FestivalDisaster`, `FestivalChaseMode`, or `FestivalLobby`. It registers only `/festivalflow`, leaving `/festival`, `/chase`, and `/hub` to the original plugins.

## Integrated server bundle: v1.2.8

A public-safe Paper 1.21.1 server bundle was prepared from the supplied v1.2.7 server archive with FestivalFlow 0.2.1 and resource pack v0.7.9. It preserves five world folders and seven plugin JARs, but removes player-specific inventories/progress and operator/whitelist/user-cache entries. The Paper JAR and regenerable runtime caches are downloaded/recreated at first startup. The ZIP is prepared locally but is not yet attached as a GitHub Release asset; use [deployment/UPLOAD_TO_GITHUB_RELEASE.ps1](deployment/UPLOAD_TO_GITHUB_RELEASE.ps1) to publish it from Windows. See [deployment/README_SERVER_PACKAGE_KO.md](deployment/README_SERVER_PACKAGE_KO.md).

Public bundle checksum: SHA-256 `81b8543f21ac6587b2cd17317cddbd96bb75c5bff732210de963b27d12bc8cf3` (9,340,090 bytes). See `deployment/SERVER_BUNDLE_HASHES.txt`.

Package verification:
- The public ZIP CRC check passed for all 192 entries.
- Five world folders and seven plugin JARs are included.
- Player playerdata/stats/advancements are absent; ops/whitelist/usercache JSON files are empty.
- Paper build #133 is downloaded from the official Paper endpoint and SHA-256 checked before startup; generated Paper caches are recreated.
- FestivalFlow 0.2.1 is the seventh plugin; the resource pack is v0.7.9.
- The server's resource-pack URL remains blank until the owner supplies an HTTPS hosting URL. Its SHA-1 is prefilled.
- The original `eula=true` value is preserved, but the operator must personally review and accept the current Minecraft EULA before launch.
- The server process was not started; live multiplayer testing remains outstanding.
- Public distribution intentionally does not retain player inventories, positions, statistics or advancements.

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

- `deployment/README_SERVER_PACKAGE_KO.md` — sanitized server bundle contents, install and resource-pack URL requirements.
- `deployment/UPLOAD_TO_GITHUB_RELEASE.ps1` — SHA-256-verifying Windows uploader for the public Release asset.
- `deployment/CHECK_SERVER_FILES.ps1` / `4_VERIFY_SERVER_FILES.bat` — Windows SHA-256 verification for Paper, seven plugins and the resource pack.
- `deployment/RESOURCEPACK_HASHES.txt` — v0.7.9 hashes.

## Project contents

- `src/` — FestivalFlow source and flow-state tests.
- `resourcepack/` — v0.7.9 ZIP, version note, and SHA-256 checksum.
- `docs/LEGACY_INTEGRATION_AUDIT_KO.md` — analysis of the supplied server files and integration constraints.
- `tools/validate_resourcepack.py` — static resource-pack validator.

The source repository itself excludes server runtime files and world binaries. The separately published server bundle includes map/world data only; player-specific data and access-control entries are deliberately excluded.
