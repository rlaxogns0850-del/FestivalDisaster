package io.github.festivaldisaster.flow.core;

/** Pure state machine for the shared-lobby game sequence. */
public final class FlowSession {
    private FlowMode mode;
    private FlowStage stage = FlowStage.IDLE;

    public boolean begin(FlowMode selectedMode) {
        if (selectedMode == null || stage != FlowStage.IDLE) {
            return false;
        }
        mode = selectedMode;
        stage = selectedMode == FlowMode.CHASE_ONLY ? FlowStage.CHASE_RUNNING : FlowStage.MAFIA_RUNNING;
        return true;
    }

    public TransitionDecision onMafiaEnded(boolean manuallyStopped) {
        if (stage != FlowStage.MAFIA_RUNNING) {
            return TransitionDecision.NONE;
        }
        if (manuallyStopped) {
            reset();
            return TransitionDecision.COMPLETE;
        }
        if (mode == FlowMode.MAFIA_THEN_CHASE) {
            stage = FlowStage.CHASE_RUNNING;
            return TransitionDecision.START_CHASE;
        }
        reset();
        return TransitionDecision.COMPLETE;
    }

    public boolean finishChase() {
        if (stage != FlowStage.CHASE_RUNNING) {
            return false;
        }
        reset();
        return true;
    }

    public void abort() {
        reset();
    }

    public FlowMode mode() {
        return mode;
    }

    public FlowStage stage() {
        return stage;
    }

    private void reset() {
        mode = null;
        stage = FlowStage.IDLE;
    }
}
