package io.github.festivaldisaster.flow.evidence;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Round-scoped ledger that prevents duplicated station rewards when the legacy
 * plugin assigns its eight mission templates cyclically to up to sixteen players.
 */
public final class EvidenceRoundLedger {
    private final Map<String, UUID> rewardOwners = new HashMap<>();
    private final Set<String> rewardedStations = new HashSet<>();
    private final Set<String> publishedClues = new HashSet<>();

    /**
     * Reserves one station's reward for the first participant who completes it.
     * The same owner may retry if their inventory was full; other players may not.
     */
    public synchronized boolean claimReward(String station, UUID playerId) {
        requireText(station, "station");
        if (playerId == null) {
            throw new IllegalArgumentException("playerId is required");
        }
        if (rewardedStations.contains(station)) {
            return false;
        }
        UUID owner = rewardOwners.putIfAbsent(station, playerId);
        return playerId.equals(owner == null ? playerId : owner);
    }

    public synchronized void markRewarded(String station, UUID playerId) {
        if (!claimReward(station, playerId)) {
            throw new IllegalStateException("Station reward is already claimed by another player or completed");
        }
        rewardedStations.add(station);
    }

    public synchronized boolean canPublish(String clueKey) {
        requireText(clueKey, "clueKey");
        return !publishedClues.contains(clueKey);
    }

    public synchronized boolean markPublished(String clueKey) {
        requireText(clueKey, "clueKey");
        return publishedClues.add(clueKey);
    }

    public synchronized boolean isRewarded(String station) {
        requireText(station, "station");
        return rewardedStations.contains(station);
    }

    public synchronized void reset() {
        rewardOwners.clear();
        rewardedStations.clear();
        publishedClues.clear();
    }

    private static void requireText(String value, String name) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(name + " is required");
        }
    }
}
