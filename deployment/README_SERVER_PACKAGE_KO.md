# FestivalDisaster 통합 서버 패키지 v1.2.8

기준: Paper 1.21.1 build #133 / Java 21 / FestivalFlow 0.2.1-SNAPSHOT

## 패키지 내용

제작 결과물은 별도 ZIP으로 전달합니다. ZIP은 사용자가 제공한 v1.2.7 서버 폴더를 바탕으로 다음 항목을 적용한 실행 폴더입니다.

- Paper 1.21.1 build #133 서버 JAR 및 기존 실행 스크립트
- 기존 6개 플러그인 JAR, 설정, 월드 데이터 보존
- FestivalFlow 0.2.1 플러그인 JAR와 기본 설정 파일
- 리소스팩 v0.7.9와 v0.7.8 롤백용 사본
- 4개 새 증거 스테이션 모델 5121~5124
- 한국어 설치 안내, SHA-256 검사 스크립트, 소스 프로젝트

## 적용된 변경

- OP의 `/festivalflow menu`: 마피아만 / 추격전만 / 마피아→추격전
- 기존 로비 입장대는 계속 `/festival join`, `/chase join`을 실행
- 기존 월드 `festival_lobby`, `festival_disaster_manor_v6`, `festival_chase_440_v7` 유지
- 기존 여섯 플러그인과 Paper 서버 JAR는 바이트 단위로 보존
- 동일 미션 스테이션이 여러 플레이어에게 배정되는 문제에 맞춰 신규 단서는 해당 라운드의 최초 완료자 한 명에게만 지급
- 리소스팩 SHA-1을 `server.properties`에 기록. `resource-pack=` URL은 호스팅 주소를 받지 않았으므로 빈 값 유지

## 설치/시작

1. ZIP을 새 폴더에 압축 해제합니다.
2. 현재 Minecraft EULA를 직접 읽고 동의했는지 확인합니다. 패키지의 `eula.txt`는 원본 서버의 `eula=true` 값을 보존했습니다. 동의하지 않았다면 `false`로 바꾸고 실행하지 마세요.
3. 64비트 Java 21을 설치합니다.
4. `4_VERIFY_SERVER_FILES.bat`를 실행하거나 `2_START_SERVER.bat`을 실행합니다. 시작 스크립트가 Paper 다운로드/검증 후 핵심 JAR와 리소스팩 SHA-256을 검사합니다.
5. OP가 공용 로비에서 `/festivalflow menu`를 실행합니다.

**포함된 기존 월드는 이미 생성되어 있습니다.** `/festival map create` 또는 `/chase map create`를 다시 실행하지 마세요.

## 리소스팩 자동 배포

패키지에는 리소스팩 ZIP이 들어 있지만 공용 HTTPS 호스팅 URL은 포함되어 있지 않습니다. 따라서 `server.properties`의 `resource-pack=`은 비워 두었습니다.

플레이어가 직접 설치하려면 `CLIENT_RESOURCE_PACK`의 v0.7.9 ZIP을 `%appdata%\\.minecraft\\resourcepacks`에 복사하고 게임 설정에서 활성화합니다.

자동 배포를 원한다면 운영자가 ZIP을 직접 다운로드 가능한 HTTPS 주소로 호스팅한 뒤 `resource-pack=`에 URL을 입력해야 합니다. `resource-pack-sha1`은 v0.7.9의 SHA-1로 이미 설정되어 있습니다.

## 검증 결과

- 원본 ZIP CRC 검사 통과
- 기존 월드 데이터 77개 파일 원본과 바이트 동일
- 기존 게임/로비 플러그인 6개 JAR 원본과 바이트 동일
- Paper build #133 SHA-256 일치
- 신규 FestivalFlow 0.2.1 JAR, plugin.yml, Java 21 class major 65 확인
- 설정 YAML에서 로비 월드·최소 4명·최대 16명 및 네 스테이션 매핑 확인
- 리소스팩 59개 JSON, 모델/텍스처/사운드 참조와 네 재료/CMD 매핑 검사 통과
- 전체 패키지 정적 검사 32/32 통과

실제 서버 프로세스 기동 및 4~16명 인게임 테스트는 수행하지 않았습니다. 이 저장소에는 월드·화이트리스트·운영자 정보가 포함된 개인 서버 ZIP을 업로드하지 않고, 소스와 배포 검수 도구만 보관합니다.


## Final ZIP checksum
- File: `FestivalDisaster-Server-v1.2.8-Paper-1.21.1.zip`
- Size: 220,764,827 bytes
- SHA-256: `805672f0d599fa8be2bed79a14aeaf11ea8c0a8ab7ed3165d6b210675089226d`
- SHA-1: `79bd81bcb8f1a93222cf13994203ff8f4a746cac`
- 318 entries; ZIP integrity verified.
- See `deployment/SERVER_BUNDLE_HASHES.txt`.
