package io.github.festivaldisaster.flow.evidence;

import java.util.List;

/**
 * The four station keys already present in the supplied manor config but not rewarded
 * by FestivalDisaster 0.9.8's EvidenceFragmentListener.
 *
 * These are new supplemental clue texts. The legacy clues and their behavior are untouched.
 */
public final class EvidenceClueCatalog {
    private EvidenceClueCatalog() {
    }

    public static List<EvidenceClueSpec> defaults() {
        return List.of(
                new EvidenceClueSpec(
                        "puppet", "PAPER", 5121, "puppet_script_fragment",
                        "인형극 대본 조각", "마지막 장면의 지시문이 다른 잉크로 수정되어 있다.",
                        "서쪽 도서관·기록 보관실",
                        "인형극 대본의 마지막 장면만 다른 잉크로 덧씌워져 있다. 수정된 지시는 공연 순서와 달리 특정 인물이 무대 뒤로 먼저 이동하도록 유도한다."
                ),
                new EvidenceClueSpec(
                        "candy", "SUGAR", 5122, "candy_sugar_crystal",
                        "이상한 설탕 결정", "사탕 포장지 안쪽에서 쓴 향이 나는 결정이 발견됐다.",
                        "동쪽 주방·식당",
                        "사탕 포장지 안쪽에 쓴 향이 남은 설탕 결정이 붙어 있다. 같은 결정은 조리대의 다른 재료에서는 발견되지 않아, 포장한 뒤 누군가 내용물을 손댔을 가능성이 있다."
                ),
                new EvidenceClueSpec(
                        "lantern", "GLASS_BOTTLE", 5123, "lantern_glass_fragment",
                        "금 간 등불 유리", "유리 안쪽에 그을음과 얇은 기름 막이 남아 있다.",
                        "동쪽 온실·등불 구역",
                        "등불 유리 안쪽에 그을음과 얇은 기름 막이 남아 있다. 외부 충격으로 깨진 흔적보다 심지 쪽에서 불꽃이 비정상적으로 커진 흔적에 가깝다."
                ),
                new EvidenceClueSpec(
                        "fortune", "AMETHYST_SHARD", 5124, "fortune_crystal_fragment",
                        "탁해진 수정구 조각", "표면에 같은 방향으로 난 미세한 흠집이 있다.",
                        "동쪽 천문대·점술 구역",
                        "수정구 조각 표면에 한 방향으로 난 얕은 흠집이 남아 있다. 점술 기록의 시각과 시계탑 기록이 맞지 않아, 사건 전후의 시간 기록을 다시 확인해야 한다."
                )
        );
    }
}
