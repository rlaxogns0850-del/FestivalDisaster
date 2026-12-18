package io.github.festivaldisaster.flow.evidence;

/** Resource-pack-backed clue definition for one of the four expansion stations. */
public record EvidenceClueSpec(
        String station,
        String material,
        int customModelData,
        String key,
        String itemName,
        String shortDescription,
        String zone,
        String evidenceDescription
) {
    public EvidenceClueSpec {
        if (station == null || station.isBlank()) throw new IllegalArgumentException("station is required");
        if (material == null || material.isBlank()) throw new IllegalArgumentException("material is required");
        if (customModelData <= 0) throw new IllegalArgumentException("customModelData must be positive");
        if (key == null || key.isBlank()) throw new IllegalArgumentException("key is required");
        if (itemName == null || itemName.isBlank()) throw new IllegalArgumentException("itemName is required");
        if (shortDescription == null || shortDescription.isBlank()) throw new IllegalArgumentException("shortDescription is required");
        if (zone == null || zone.isBlank()) throw new IllegalArgumentException("zone is required");
        if (evidenceDescription == null || evidenceDescription.isBlank()) throw new IllegalArgumentException("evidenceDescription is required");
    }
}
