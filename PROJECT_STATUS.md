# 제작 상태 — FestivalFlow 통합 서버 v1.2.8

작업일: 2026-12-18
기준 자료: 사용자가 제공한 `Festival-Two-Games-Paper-Server-v1.2.7-SharedLobby.zip` 및 `FestivalDisaster-UI-ResourcePack-1.21.1-v0.7.8.zip`

## 세 번째 마일스톤 — 전체 서버 패키지 v1.2.8 생성 완료

- 사용자가 제공한 Paper 1.21.1 서버 ZIP을 기준으로 실행 폴더를 재구성하고 FestivalFlow 0.2.1과 리소스팩 v0.7.9를 통합했습니다.
- 기존 월드 5개(world, world_the_end, festival_lobby, festival_disaster_manor_v6, festival_chase_440_v7)의 77개 파일을 원본 ZIP과 바이트 비교해 동일함을 확인했습니다.
- 기존 플러그인 6개 JAR와 Paper 1.21.1 build #133 JAR도 SHA-256/바이트 비교로 원본과 동일함을 확인했습니다.
- FestivalFlow를 일곱 번째 플러그인으로 추가하고 `plugins/FestivalFlow/config.yml`을 JAR 내부 기본 설정에서 복사했습니다.
- v0.7.8 리소스팩 원본을 롤백용으로 보관하고 v0.7.9를 활성 배포 팩으로 교체했습니다.
- `server.properties`는 MOTD와 리소스팩 SHA-1만 변경했습니다. URL은 실제 HTTPS 호스팅 주소가 없으므로 빈 값으로 유지했습니다.
- 원본 `eula=true`, 화이트리스트, 운영자 파일을 그대로 보존했습니다. 현재 EULA 동의 여부는 서버 운영자가 직접 확인해야 합니다.
- 전체 배포 폴더 정적 검수 32/32 통과. 기존 월드/플러그인 보존, JAR/설정 메타데이터, resource pack 59 JSON 및 네 CMD/model mapping 검사 포함.
- 최종 ZIP: 220,764,827 bytes, SHA-256 `805672f0d599fa8be2bed79a14aeaf11ea8c0a8ab7ed3165d6b210675089226d`; 압축 CRC 및 318 entries 확인.
- Windows PowerShell 검수기는 패키지에 포함했지만, 이 Linux 작업 환경에는 PowerShell 실행기가 없어 실제 Windows 실행 검사는 하지 않았습니다.
- Paper 서버 프로세스를 실행하거나 월드에 쓰기를 수행하지 않았습니다. 실제 4~16명 플레이 테스트는 남아 있습니다.
- 개인 월드/ops/whitelist가 들어간 전체 서버 ZIP은 공개 GitHub에 올리지 않았습니다. 소스, 설치 안내와 검수 도구를 저장소에 커밋했습니다.

## 두 번째 마일스톤 — 0.2.1-SNAPSHOT 빌드·검수 완료

- 추가 구현: `puppet`, `candy`, `lantern`, `fortune` 네 미션의 증거 아이템 지급 및 공개 처리.
- 5121~5124 리소스팩 모델·기본 재료 매핑 완료.
- 기존 `GameManager.addEvidence(zone, description, false)` 기록부에 연동.
- 기존 `assignMissions()` 바이트코드를 확인해 8개 스테이션이 참가자 수에 따라 순환 배정됨을 확인했고, 동일 스테이션 증거는 라운드마다 최초 완료자 한 명에게만 지급하도록 수정.
- 인벤토리가 가득 찬 경우 최초 완료자의 스테이션 예약을 유지해 다른 참가자에게 중복 지급되지 않도록 보완.
- 기존 로비 월드/최소·최대 인원/자동 참가/전환 지연 설정을 config.yml에 보존.
- 이번 새 단서 문구는 리소스팩 명칭과 station 주제를 바탕으로 새로 작성한 편집 가능한 초안이며, 기존 플러그인 원문을 복원한 문구가 아님.
- GitHub Actions run 24 (`50255827412`, commit `7266a30`)에서 Java 21 + Paper API 1.21.1 기반 `gradle clean test build` 성공.
- JUnit 15개 테스트(흐름 상태 7개 + 증거 카탈로그 3개 + 라운드별 스테이션 보상 원장 5개) 통과.
- 빌드 JAR `FestivalFlow-0.2.1-SNAPSHOT.jar` 30,743 bytes, SHA-256 `a1f89b495bd311dc2a005844addae3acc5b0595195e50561c8b304e8088da974`.
- ZIP에서 JAR를 추출해 CRC, `plugin.yml` 0.2.1, 메인 클래스 및 9개 class 파일(Java major 65) 확인.
- JAR 내장 config.yml에서 `festival_lobby`, 최소 4명, 최대 16명 및 5121~5124 네 station 구성이 보존된 것까지 검증.

## 0.1.0 마일스톤 — 구현 항목

- 기존 서버를 새로 만들거나 기존 게임 플러그인을 대체하지 않는 별도 `FestivalFlow` 플러그인 구조로 전환했습니다.
- 기존 `/festival`, `/chase`, `/hub` 명령어를 등록하지 않습니다. 새 관리자 명령은 `/festivalflow`입니다.
- 게임 선택 메뉴: 마피아/추리, 추격전, 마피아→추격전.
- 기존 FestivalDisaster의 공개 `GameManager.getQueue()`, `getParticipants()`, `getState()`를 통해 대기열과 상태를 읽습니다.
- 기존 FestivalChaseMode 1.5.0의 현재 JAR에서 확인된 `joined`, `phase` 필드를 읽기 전용 reflection으로 확인합니다.
- 마피아가 `ENDED`로 바뀌면 참가 UUID를 보존하고, 연속 모드에서 같은 온라인 참가자들을 추격전 대기열에 등록한 뒤 `/chase start`를 실행하도록 연결했습니다.
- 관리자 `/festival stop`이 감지되면 자동 추격전 전환을 취소합니다.
- 추격전의 `WAITING` 복귀를 감지해 시퀀스를 종료합니다.
- 마피아→추격전 전환 직전 외부 추격전 대기 참가자가 섞였는지 검사하고, 추격전의 참가 등록 명령이 실제로 반영됐는지 재확인합니다.
- 자동 참가 여부, 최소/최대 인원, 전환 대기 틱을 설정으로 분리했습니다.
- 리소스팩 v0.7.8의 1.21.1 호환성 문제를 수정한 v0.7.9 ZIP을 생성했습니다.

## 확인된 정적 분석 사실

- 기존 서버에는 FestivalDisaster 0.9.8, FestivalChaseMode 1.5.0, FestivalLobby 1.0.1, FestivalChaseBackdrop 1.0.0, FestivalServerDefaults 1.0.1, FestivalWorldPolish 1.0.4가 있습니다.
- 기존 월드: `festival_lobby`, `festival_disaster_manor_v6`, `festival_chase_440_v7` 등.
- FestivalDisaster 0.9.8의 증거 데이터 매핑은 5113~5120까지만 확인했습니다.
- 리소스팩에는 5121~5124 모델도 있지만 현재 제공된 FestivalDisaster 0.9.8의 게임 로직에서 지급·등록 매핑은 확인되지 않았습니다.
- 기존 두 핵심 게임 플러그인의 전체 소스는 제공되지 않았으므로 바이너리를 그대로 유지하고 외부 확장 플러그인으로 연동합니다.
- 0.2.1의 보상 중복 방지 코드는 Paper API Gradle 빌드와 단위 테스트를 통과했지만, 실제 인게임에서 플레이어 여러 명이 동시에 미션을 완료하는 테스트는 아직 하지 않았습니다.

## 검수 결과 (0.2.1 기준)

| 항목 | 결과 | 검수 방식 |
|---|---|---|
| Java 21 문법 및 바이트코드 생성 | 통과 | 임시 최소 Bukkit API 스텁에 대한 `javac --release 21` 컴파일 |
| 실제 Paper API 1.21.1 기반 Gradle 빌드 | 통과 | GitHub Actions run 24, Java 21, `gradle clean test build` 성공 |
| 상태 흐름 / 증거 카탈로그 / 보상 중복 방지 | 통과 | 15개 JUnit 테스트: 상태 전이 7개 + 카탈로그 3개 + 라운드 원장 5개 |
| GitHub Actions 플러그인 산출물 | 통과 | `FestivalFlow-0.2.1-SNAPSHOT.jar` artifact 업로드 및 다운로드 후 JAR 내부 확인 |
| JAR 내부 메타데이터 | 통과 | `plugin.yml` 0.2.1, 메인 클래스, 9개 class 파일, Java class major version 65 확인 |
| plugin.yml / config.yml | 통과 | YAML 파서 로드 |
| 리소스팩 ZIP 무결성 | 통과 | ZIP CRC 검사 |
| 리소스팩 JSON | 통과 | 전체 JSON 59개 파싱 |
| CustomModelData 1.21.1 형식 | 통과 | 숫자형 predicate 및 오름차순 검사 |
| 모델/텍스처/사운드 경로 | 통과 | 참조 리소스 존재 검사 |
| 기존 PNG / OGG 보존 | 통과 | 원본 v0.7.8과 수정본 v0.7.9의 46개 PNG/OGG 바이트 비교 |
| 실제 Paper 서버 설치/기동 | 미실행 | Paper API Gradle 빌드만 완료. 실제 서버 프로세스 기동은 미실행 |
| 4~16명 플레이 테스트 | 미실행 | 실제 온라인 플레이어 환경 필요 |
| 인게임 시각 검수 | 미실행 | 실제 클라이언트 리소스팩/서버 연결 필요 |

## 아직 남은 작업

- 실제 서버에 FestivalFlow JAR 설치 후 메뉴, 포털 대기열, Mafia 종료→Chase 자동 전환을 4명 이상으로 테스트.
- 추가 구현한 CustomModelData 5121~5124 증거 지급/등록 로직의 실제 서버 인게임 검증.
- 역할 GUI/증거 UI/미션 GUI/추격전 UI의 실제 리소스팩 연결 상태 확인.
- 기존 월드의 구조물/실내 조명/건축 상태에 대한 인게임 시각 검수.
- 추격전 플러그인 내부 `joined`/`phase` 필드가 업데이트 시 바뀌면 연동부를 다시 맞춰야 합니다.

## 서버 패키지에서 미완료인 검증

- Windows 11에서 `2_START_SERVER.bat` 실행 후 Paper 콘솔의 플러그인 enable 로그 확인.
- OP 메뉴의 3개 선택지, 좌우 로비 입장대, 증거 공개 게시판과 4~16명 연속 진행 실플레이.
- 리소스팩 자동 다운로드는 실제 HTTPS URL 설정 후 별도 확인해야 합니다.

## 안전 / 보존

- 원본 서버 ZIP 및 세 월드 데이터를 덮어쓰거나 변경하지 않았습니다.
- EULA 설정을 변경하거나 Paper 서버를 실행하지 않았습니다.
- 서버 운영 파일, 월드, 플레이어 데이터, 운영자 목록은 GitHub에 업로드하지 않습니다.
- 이 상태는 서버 패키지까지 구성한 3차 마일스톤이며, 실서버 플레이 검증 완료 상태가 아닙니다.
