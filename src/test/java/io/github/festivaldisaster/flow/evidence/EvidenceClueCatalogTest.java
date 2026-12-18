package io.github.festivaldisaster.flow.evidence;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceClueCatalogTest {
    @Test
    void coversAllFourPreviouslyUnrewardedManorStations() {
        Set<String> stations = EvidenceClueCatalog.defaults().stream()
                .map(EvidenceClueSpec::station)
                .collect(Collectors.toSet());
        assertEquals(Set.of("puppet", "candy", "lantern", "fortune"), stations);
    }

    @Test
    void usesTheResourcePackMaterialsAndModelIds() {
        var specs = EvidenceClueCatalog.defaults();
        assertEquals("PAPER", specs.get(0).material());
        assertEquals(5121, specs.get(0).customModelData());
        assertEquals("SUGAR", specs.get(1).material());
        assertEquals(5122, specs.get(1).customModelData());
        assertEquals("GLASS_BOTTLE", specs.get(2).material());
        assertEquals(5123, specs.get(2).customModelData());
        assertEquals("AMETHYST_SHARD", specs.get(3).material());
        assertEquals(5124, specs.get(3).customModelData());
    }

    @Test
    void stationAndMaterialModelMappingsAreUniqueAndComplete() {
        Set<String> stations = new HashSet<>();
        Set<String> items = new HashSet<>();
        for (EvidenceClueSpec spec : EvidenceClueCatalog.defaults()) {
            assertTrue(stations.add(spec.station()));
            assertTrue(items.add(spec.material() + ":" + spec.customModelData()));
            assertFalse(spec.evidenceDescription().isBlank());
            assertFalse(spec.zone().isBlank());
        }
        assertEquals(4, stations.size());
        assertEquals(4, items.size());
    }
}
