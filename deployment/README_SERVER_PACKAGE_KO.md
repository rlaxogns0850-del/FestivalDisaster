# FestivalDisaster 통합 서버 패키지 v1.2.8

기준: Paper 1.21.1 build #133 / Java 21 / FestivalFlow 0.2.1-SNAPSHOT

## 패키지 내용

제작 결과물은 별도 ZIP으로 전달합니다. ZIP은 사용자가 제공한 v1.2.7 서버 폴더를 바탕으로 다음 항목을 적용한 실행 폴더입니다.

- Paper 공식 다운로드/해시 검증 실행 스크립트 (첫 실행 때 Paper 1.21.1 build #133 다운로드)
- 기존 6개 플러그인 JAR, 설정, 월드 데이터 보존
- FestivalFlow 0.2.1 플러그인 JAR와 기본 설정 파일
- 리소스팩 v0.7.9와 v0.7.8 롤백용 사본
- 4개 새 증거 스테이션 모델 5121~5124
- 한국어 설치 안내, SHA-256 검사 스크립트, 소스 프로젝트

## 적용된 변경

- OP의 `/festivalflow menu`: 마피아만 / 추격전만 / 마피아→추격전
- 기존 로비 입장대는 계속 `/festival join`, `/chase join`을 실행
- 기존 월드 `festival_lobby`, `festival_disaster_manor_v6`, `festival_chase_440_v7` 유지
- 기존 여섯 플러그인과 FestivalFlow 플러그인 JAR 7개는 포함; Paper JAR은 용량을 줄이기 위해 제외하고 첫 실행 시 공식 배포처에서 검증 다운로드
- 동일 미션 스테이션이 여러 플레이어에게 배정되는 문제에 맞춰 신규 단서는 해당 라운드의 최초 완료자 한 명에게만 지급
- 리소스팩 SHA-1을 `server.properties`에 기록. `resource-pack=` URL은 호스팅 주소를 받지 않았으므로 빈 값 유지

## 설치/시작

1. ZIP을 새 폴더에 압축 해제합니다.
2. 현재 Minecraft EULA를 직접 읽고 동의했는지 확인합니다. 패키지의 `eula.txt`는 원본 서버의 `eula=true` 값을 보존했습니다. 동의하지 않았다면 `false`로 바꾸고 실행하지 마세요.
3. 64비트 Java 21을 설치합니다.
4. 인터넷 연결 상태에서 `4_VERIFY_SERVER_FILES.bat` 또는 `2_START_SERVER.bat`을 실행합니다. 두 스크립트 모두 먼저 공식 Paper 1.21.1 build #133을 내려받아 SHA-256을 검증합니다. Paper가 첫 시작 중 나머지 런타임 라이브러리와 캐시를 재생성합니다.
5. OP가 공용 로비에서 `/festivalflow menu`를 실행합니다.

**포함된 기존 월드는 이미 생성되어 있습니다.** `/festival map create` 또는 `/chase map create`를 다시 실행하지 마세요.

## 리소스팩 자동 배포

패키지에는 리소스팩 ZIP이 들어 있지만 공용 HTTPS 호스팅 URL은 포함되어 있지 않습니다. 따라서 `server.properties`의 `resource-pack=`은 비워 두었습니다.

플레이어가 직접 설치하려면 `CLIENT_RESOURCE_PACK`의 v0.7.9 ZIP을 `%appdata%\\.minecraft\\resourcepacks`에 복사하고 게임 설정에서 활성화합니다.

자동 배포를 원한다면 운영자가 ZIP을 직접 다운로드 가능한 HTTPS 주소로 호스팅한 뒤 `resource-pack=`에 URL을 입력해야 합니다. `resource-pack-sha1`은 v0.7.9의 SHA-1로 이미 설정되어 있습니다.

## 검증 결과

- 공개 ZIP CRC 검사 통과 (192개 항목)
- 5개 월드 폴더 보존: world, world_the_end, festival_lobby, manor_v6, chase_v7
- 플러그인 JAR 7개와 리소스팩 v0.7.9 포함
- ops/whitelist/usercache JSON이 빈 목록인지 확인
- 플레이어 playerdata/stats/advancements와 Paper 재생성 캐시가 패키지에 없는지 확인
- 공개 배포 ZIP SHA-256 및 SHA-1 계산/기록

실제 서버 프로세스 기동 및 4~16명 인게임 테스트는 수행하지 않았습니다. 공개 배포본은 월드 건축/지형은 포함하지만 playerdata·stats·advancements와 운영자·화이트리스트·usercache 계정 정보는 제거했습니다. 따라서 인벤토리와 개인 진행도는 보존되지 않습니다. Paper JAR 및 Paper 런타임 캐시는 첫 실행 때 내려받거나 재생성됩니다.


## Public ZIP checksum
- File: `FestivalDisaster-Server-v1.2.8-Paper-1.21.1-PUBLIC.zip`
- Size: 9,340,090 bytes
- SHA-256: `81b8543f21ac6587b2cd17317cddbd96bb75c5bff732210de963b27d12bc8cf3`
- SHA-1: `c3bbc182c6f2fdf5c9825cdc768b345ef5ed2d9c`
- 192 entries; ZIP CRC verified; player and access-list data sanitized.

## Publish as a GitHub Release
The binary ZIP is not yet attached to a GitHub Release. The connected GitHub actions available in this chat can write repository text/code files but cannot upload binary release assets. To publish it from Windows:
1. Put the ZIP and its `.sha256` file in the repository root.
2. Install GitHub CLI, then run `gh auth login`.
3. Run `powershell -ExecutionPolicy Bypass -File .\\deployment\\UPLOAD_TO_GITHUB_RELEASE.ps1`.
The script rechecks SHA-256, then creates or updates the public `server-v1.2.8` Release and uploads the ZIP plus checksum file.

See `deployment/SERVER_BUNDLE_HASHES.txt`.
