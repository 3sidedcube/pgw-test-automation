package com.cube.qa.framework.discovery;

/**
 * Groundwater trend values as returned by the predictions API and displayed
 * in the trend badge on the Groundwater Status & Forecast panel.
 *
 * <p>The API returns human-readable strings (e.g. "Slowly falling") which are
 * displayed verbatim in the UI badge. The enum values here cover all known
 * API responses; {@link #UNKNOWN} acts as a safe fallback.
 */
public enum Trend {

    // ── Rising ────────────────────────────────────────────────────────────────
    SLOWLY_RISING("Slowly rising"),
    RAPIDLY_RISING("Rapidly rising"),

    // ── Steady ────────────────────────────────────────────────────────────────
    STEADY("Steady"),

    // ── Falling ───────────────────────────────────────────────────────────────
    SLOWLY_FALLING("Slowly falling"),
    STEADILY_FALLING("Steadily falling"),
    FALLING("Falling"),
    RAPIDLY_FALLING("Rapidly falling"),

    // ── Legacy / fallback ─────────────────────────────────────────────────────
    /** Retained for backward compatibility with browser-based discovery. */
    INCREASING("Increasing"),
    DECREASING("Decreasing"),

    UNKNOWN("Unknown");

    private final String displayName;

    Trend(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }

    /**
     * Case-insensitive lookup from any text source (API or DOM).
     * Returns {@link #UNKNOWN} if no match is found.
     */
    public static Trend fromText(String text) {
        if (text == null || text.isBlank()) return UNKNOWN;
        String normalised = text.trim();
        for (Trend t : values()) {
            if (t.displayName.equalsIgnoreCase(normalised)) return t;
        }
        return UNKNOWN;
    }

    // ── Convenience predicates ────────────────────────────────────────────────

    public boolean isRising() {
        return this == SLOWLY_RISING || this == RAPIDLY_RISING || this == INCREASING;
    }

    public boolean isFalling() {
        return this == SLOWLY_FALLING || this == STEADILY_FALLING
                || this == FALLING || this == RAPIDLY_FALLING || this == DECREASING;
    }

    public boolean isSteady() {
        return this == STEADY;
    }
}
