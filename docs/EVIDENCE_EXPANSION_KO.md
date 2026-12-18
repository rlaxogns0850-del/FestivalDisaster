# 저택 8개 미션 스테이션의 증거 확장

## 확인한 기존 동작

- 서버 설정에는 `market`, `workshop`, `haunted`, `tower`, `puppet`, `candy`, `lantern`, `fortune`의 8개 station 키가 이미 있습니다.
- 제공된 `FestivalDisaster-0.9.8.jar`의 `EvidenceFragmentListener`는 `market`, `workshop`, `haunted`, `tower` 네 station에 대해서만 단서를 선택하고 지급합니다.
- 기존 단서 8종은 CustomModelData 5113~5120이며, `GameManager`의 공개 `getMission(UUID)`, `getParticipants()`, `isParticipant(UUID)`와 private `completedMissions`, private `addEvidence(String,String,boolean)`를 이용합니다.
- 기존 리스너는 임무 클릭 뒤 완료 집합에 UUID가 들어갔는지 확인해 단서를 지급하고, 단서 우클릭 시 `ACTIVE` 또는 `MEETING`에서 증거 목록에 추가하고 아이템을 소모합니다.

## 이번 추가 구현

`FestivalFlow`에 보조 `EvidenceExpansionListener`를 추가하여 기존 0.9.8 코드/바이너리를 수정하지 않고 네 station을 보완합니다.

| Station | Material | CustomModelData | 리소스팩 모델 |
|---|---|---:|---|
| puppet | PAPER | 5121 | clue_puppet_script |
| candy | SUGAR | 5122 | clue_candy_sugar |
| lantern | GLASS_BOTTLE | 5123 | clue_lantern_glass |
| fortune | AMETHYST_SHARD | 5124 | clue_fortune_crystal |

- 완료 미션의 station 키를 읽어 해당 아이템을 한 번 지급합니다.
- 인벤토리가 가득 찬 경우 보상을 완료 처리하지 않아 공간을 비운 뒤 재시도할 수 있습니다.
- 메인 손 우클릭만 처리하고, 참가자·게임 단계·중복 공개를 검사합니다.
- 공개된 단서는 기존 `GameManager.addEvidence(zone, description, false)`를 사용해 기존 사건 게시판 데이터에 기록합니다.
- 게시 성공 시 아이템 한 개를 소모하고, 공개자 UUID는 공개하지 않습니다.
- 보상/게시 기록은 `WAITING`, `ENDED`, 새 `ROLE_REVEAL` 진입 시 초기화됩니다.
- 모든 단서 텍스트는 `config.yml`에서 수정할 수 있습니다.

## 새로 작성한 설정 문구

네 단서의 이름·설명은 기존 ZIP/JAR에서 정의된 원문을 복원한 것이 아니라, 리소스팩 모델 이름과 station 주제에 맞춰 새로 작성한 초안입니다. `plugins/FestivalFlow/config.yml`에서 서버 운영자가 문구를 편집할 수 있습니다. 기존 여덟 가지 이야기 단서의 원문으로 오해해서는 안 됩니다.

## 알려진 제한

- 기존 FestivalDisaster 0.9.8의 private 필드/메서드 이름에 의존합니다. 해당 플러그인 업데이트로 이름이 바뀌면 연결이 중지될 수 있습니다.
- 실제 Paper 서버에서 8개 station의 임무 완료, 보상 지급, 인벤토리 가득 참, 우클릭 공개, 증거 게시판 GUI 반영을 아직 실플레이로 확인하지 않았습니다.
- 기존 5113~5120 단서의 동작은 건드리지 않습니다.
