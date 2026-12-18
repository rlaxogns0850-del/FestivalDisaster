package io.github.festivaldisaster.flow.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FlowSessionTest {
    @Test
    void mafiaThenChaseAdvancesExactlyOnce() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.MAFIA_THEN_CHASE));
        assertEquals(FlowStage.MAFIA_RUNNING, session.stage());
        assertEquals(TransitionDecision.START_CHASE, session.onMafiaEnded(false));
        assertEquals(FlowStage.CHASE_RUNNING, session.stage());
        assertEquals(TransitionDecision.NONE, session.onMafiaEnded(false));
        assertTrue(session.finishChase());
        assertEquals(FlowStage.IDLE, session.stage());
    }

    @Test
    void manualMafiaStopNeverStartsChase() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.MAFIA_THEN_CHASE));
        assertEquals(TransitionDecision.COMPLETE, session.onMafiaEnded(true));
        assertEquals(FlowStage.IDLE, session.stage());
    }

    @Test
    void cannotBeginTwoSessionsAtOnce() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.MAFIA_ONLY));
        assertFalse(session.begin(FlowMode.CHASE_ONLY));
    }

    @Test
    void mafiaOnlyCompletesWithoutTransition() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.MAFIA_ONLY));
        assertEquals(TransitionDecision.COMPLETE, session.onMafiaEnded(false));
        assertEquals(FlowStage.IDLE, session.stage());
    }

    @Test
    void chaseOnlyBeginsDirectlyInChaseStage() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.CHASE_ONLY));
        assertEquals(FlowStage.CHASE_RUNNING, session.stage());
        assertTrue(session.finishChase());
        assertEquals(FlowStage.IDLE, session.stage());
    }

    @Test
    void abortAlwaysReleasesTheSession() {
        FlowSession session = new FlowSession();
        assertTrue(session.begin(FlowMode.MAFIA_THEN_CHASE));
        session.abort();
        assertEquals(FlowStage.IDLE, session.stage());
        assertNull(session.mode());
        assertTrue(session.begin(FlowMode.CHASE_ONLY));
    }

    @Test
    void nullModeIsRejected() {
        FlowSession session = new FlowSession();
        assertFalse(session.begin(null));
        assertEquals(FlowStage.IDLE, session.stage());
    }
}
