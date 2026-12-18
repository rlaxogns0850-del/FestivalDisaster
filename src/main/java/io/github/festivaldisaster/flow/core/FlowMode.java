package io.github.festivaldisaster.flow.core;

public enum FlowMode {
    MAFIA_ONLY("마피아 / 추리"),
    CHASE_ONLY("추격전"),
    MAFIA_THEN_CHASE("마피아 → 추격전");

    private final String displayName;

    FlowMode(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}
