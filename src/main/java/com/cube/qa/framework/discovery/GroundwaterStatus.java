package com.cube.qa.framework.discovery;

public enum GroundwaterStatus {

    ALL_CLEAR("All Clear"),
    FLOOD_ALERT("Flood Alert"),
    FLOOD_WARNING("Flood Warning"),
    UNKNOWN("Unknown");

    private final String displayName;

    GroundwaterStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }

    public static GroundwaterStatus fromText(String text) {
        if (text == null) return UNKNOWN;
        // Check FLOOD_WARNING before FLOOD_ALERT — both contain "Flood" so order matters
        if (text.contains("Flood Warning")) return FLOOD_WARNING;
        if (text.contains("Flood Alert"))   return FLOOD_ALERT;
        if (text.contains("All Clear"))     return ALL_CLEAR;
        return UNKNOWN;
    }

    /**
     * Maps the API's alert_status field (CLEAR / ALERT / WARNING) to this enum.
     */
    public static GroundwaterStatus fromApiStatus(String apiStatus) {
        if (apiStatus == null) return UNKNOWN;
        switch (apiStatus.toUpperCase()) {
            case "CLEAR":   return ALL_CLEAR;
            case "ALERT":   return FLOOD_ALERT;
            case "WARNING": return FLOOD_WARNING;
            default:        return UNKNOWN;
        }
    }
}
