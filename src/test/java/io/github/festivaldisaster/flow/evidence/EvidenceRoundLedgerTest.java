package io.github.festivaldisaster.flow.evidence;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EvidenceRoundLedgerTest {
    @Test
    void oneStationRewardCanOnlyBeClaimedByTheFirstCompletingPlayer() {
        EvidenceRoundLedger ledger = new EvidenceRoundLedger();
        UUID first = UUID.randomUUID();
        UUID second = UUID.randomUUID();

        assertTrue(ledger.claimReward("puppet", first));
        assertFalse(ledger.claimReward("puppet", second));
        ledger.markRewarded("puppet", first);
        assertTrue(ledger.isRewarded("puppet"));
        assertFalse(ledger.claimReward("puppet", first));
    }

    @Test
    void inventoryFullRetryKeepsTheSamePlayerAsStationOwner() {
        EvidenceRoundLedger ledger = new EvidenceRoundLedger();
        UUID owner = UUID.randomUUID();
        UUID other = UUID.randomUUID();

        assertTrue(ledger.claimReward("candy", owner));
        // A failed inventory insertion deliberately does not call markRewarded.
        assertTrue(ledger.claimReward("candy", owner));
        assertFalse(ledger.claimReward("candy", other));
        ledger.markRewarded("candy", owner);
        assertFalse(ledger.claimReward("candy", owner));
    }

    @Test
    void clueCanOnlyBePublishedOncePerRound() {
        EvidenceRoundLedger ledger = new EvidenceRoundLedger();
        assertTrue(ledger.canPublish("puppet_script_fragment"));
        assertTrue(ledger.markPublished("puppet_script_fragment"));
        assertFalse(ledger.canPublish("puppet_script_fragment"));
        assertFalse(ledger.markPublished("puppet_script_fragment"));
    }

    @Test
    void resetAllowsTheSameStationAndClueInTheNextRound() {
        EvidenceRoundLedger ledger = new EvidenceRoundLedger();
        UUID first = UUID.randomUUID();
        ledger.claimReward("fortune", first);
        ledger.markRewarded("fortune", first);
        ledger.markPublished("fortune_crystal_fragment");

        ledger.reset();

        assertFalse(ledger.isRewarded("fortune"));
        assertTrue(ledger.claimReward("fortune", UUID.randomUUID()));
        assertTrue(ledger.canPublish("fortune_crystal_fragment"));
    }

    @Test
    void invalidClaimsAreRejected() {
        EvidenceRoundLedger ledger = new EvidenceRoundLedger();
        assertThrows(IllegalArgumentException.class, () -> ledger.claimReward("", UUID.randomUUID()));
        assertThrows(IllegalArgumentException.class, () -> ledger.claimReward("puppet", null));
    }
}
