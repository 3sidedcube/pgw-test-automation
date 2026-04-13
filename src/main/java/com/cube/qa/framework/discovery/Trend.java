package com.cube.qa.framework.discovery;

public enum Trend {

    INCREASING("Increasing"),
    DECREASING("Decreasing"),
    STEADY("Steady"),
    UNKNOWN("Unknown");

    private final String displayName;

    Trend(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public static Trend fromText(String text) {
        if (text == null) return UNKNOWN;
        if (text.equalsIgnoreCase("Increasing")) return INCREASING;
        if (text.equalsIgnoreCase("Decreasing")) return DECREASING;
        if (text.equalsIgnoreCase("Steady"))     return STEADY;
        return UNKNOWN;
    }
}
