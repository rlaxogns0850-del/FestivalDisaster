# 기존 서버 통합 분석

분석 대상: `Festival-Two-Games-Paper-Server-v1.2.7-SharedLobby.zip` (사용자 제공)
대상 서버: Paper 1.21.1 / Java 21

## 기존 구성 보존 원칙

기존 서버에는 다음 플러그인이 포함되어 있습니다.

- FestivalDisaster 0.9.8 — 저택 마피아/추리 게임
- FestivalChaseMode 1.5.0 — 왕도 추격전
- FestivalLobby 1.0.1 — 공용 로비 및 `/hub`
- FestivalChaseBackdrop 1.0.0
- FestivalServerDefaults 1.0.1
- FestivalWorldPolish 1.0.4

월드 폴더는 `festival_lobby`, `festival_disaster_manor_v6`, `festival_chase_440_v7` 등이 포함되어 있습니다. 이 프로젝트의 새 플러그인은 월드를 새로 만들거나 기존 플러그인 이름/명령어를 가로채지 않습니다.

## 확인한 기존 API와 명령어

`FestivalDisaster 0.9.8` 바이너리의 정적 분석에서 다음 접근점을 확인했습니다.

- 메인 플러그인: `io.github.festivaldisaster.FestivalDisasterPlugin`
- 공개 메서드: `getGameManager()`
- `GameManager` 공개 메서드: `getQueue()`, `getParticipants()`, `getState()`
- 상태: `WAITING`, `ROLE_REVEAL`, `ACTIVE`, `MEETING`, `ENDED`
- 참가/시작/중단 명령: `/festival join`, `/festival start`, `/festival stop`
- 게임 종료 시 참가자 스냅샷을 복구하고 참가자 컬렉션을 비우며, 약 120틱 뒤 `ENDED`에서 `WAITING`으로 돌아가는 지연 초기화가 확인됩니다.

`FestivalChaseMode 1.5.0` 바이너리의 정적 분석에서 다음을 확인했습니다.

- 메인 플러그인: `io.github.festivaldisaster.chase.FestivalChasePlugin`
- 명령: `/chase join`, `/chase start`, `/chase stop`
- 플레이 시작은 OP 플레이어가 실행해야 하며 기본 시작 조건은 접속 중인 참가자 4명 이상입니다.
- 내부 참가자 필드 `joined`와 단계 필드 `phase`는 현재 JAR에서 확인했지만 공개 API가 아닙니다. FestivalFlow는 해당 필드를 읽기 전용 reflection으로 확인합니다.
- 추격전 종료 시 phase가 `WAITING`으로 바뀌고 참가자/팀/스냅샷 컬렉션이 초기화됩니다.

기존 소스가 제공되지 않은 두 핵심 게임 플러그인은 바이너리 동작을 유지하고, FestivalFlow가 기존 명령과 공개 API를 통해 조율합니다. `FestivalDisaster`와 `/hub` 명령을 새 플러그인에서 다시 등록하지 않습니다.

## FestivalFlow 0.1.0 기능 범위

- `/festivalflow menu`: OP용 게임 선택 메뉴
- `/festivalflow start mafia|chase|both`: 선택한 기존 게임을 시작
- `/festivalflow status`: 현재 흐름과 기존 게임 상태 확인
- `/festivalflow stop`: 현재 기존 게임에 중단 명령 전달
- `both` 모드에서 마피아 상태가 `ENDED`로 전환되면 참가 UUID를 기반으로 추격전 참가를 등록하고, 등록 결과를 확인한 뒤 `/chase start`를 호출
- 전환 직전 추격전 대기열에 선택되지 않은 외부 참가자가 섞이면 자동 전환을 거부
- `/festival stop`이 감지된 경우 연속 추격전으로 넘어가지 않도록 중단
- 공용 로비에 이미 입장한 플레이어는 마피아 `getQueue()` 또는 추격전 내부 참가자 집합을 읽어 기존 참가 상태를 보존

## 의도적인 제한과 주의사항

- `/festivalflow`는 호스트(OP)가 시작하는 관리자 도구입니다. 모든 공용 로비 이용자가 모드를 직접 변경하지는 못합니다.
- `auto-join-all-in-hub: true`이면 `festival_lobby` 월드 안에 있는 온라인 플레이어를 시작 시 자동으로 참가 대기열에 등록합니다. 관전자/대기자를 분리해야 하면 이 설정을 `false`로 바꾸고 각 게임의 기존 참가 명령을 이용해야 합니다.
- 추격전의 `joined`와 `phase`는 제공된 1.5.0 JAR에만 존재하는 비공개 필드입니다. 추격전 플러그인 업데이트 시 이름/형태가 바뀌면 호환성 확인과 수정이 필요합니다.
- 수동 `/festival stop` 및 `/festivalflow stop`은 감지합니다. 다른 외부 플러그인이 Java API를 직접 호출하여 마피아 게임을 강제로 종료하는 상황은 감지하지 못할 수 있습니다.
- 자동 연속 모드는 게임 내부의 `ENDED` 상태 전환을 기반으로 합니다. 서버 운영 중 실제 플레이어 4명 이상으로 Paper 1.21.1 통합 테스트를 반드시 해야 합니다.
- 제공된 두 핵심 게임 JAR의 전체 소스는 ZIP에 없으므로 해당 플러그인의 기존 내부 구현을 수정하거나 완전히 검증했다고 주장하지 않습니다.

## 리소스팩 호환성

별도 제공된 v0.7.8 리소스팩의 `pack_format: 34`는 1.21.1 대상과 맞지만, 4개 모델 파일에 `custom_model_data: {"value": N}` 형태가 존재했습니다. v0.7.9에서는 이를 1.21.1 숫자형 predicate로 바꾸고 PAPER 오버라이드 순서를 정렬했습니다.

제공된 FestivalDisaster 0.9.8 바이너리의 증거 매핑은 5113~5120으로 확인됩니다. 리소스팩에 포함된 5121~5124는 현재 바이너리의 증거 지급/등록 로직에서 확인되지 않았으므로, 다음 별도 게임 로직 확장 대상으로 남깁니다.
