package com.cube.qa.framework.discovery;

/**
 * The five forecast horizons exposed by the predictions API and the tab menu.
 */
public enum ForecastHorizon {

    TODAY("Today", "TODAY"),
    TOMORROW("Tomorrow", "TOMORROW"),
    NEXT_WEEK("Next Week", "NEXT_WEEK"),
    TWO_WEEKS("Two Weeks", "TWO_WEEKS"),
    NEXT_MONTH("Next Month", "NEXT_MONTH");

    /** Label shown on the forecast tab radio button in the UI. */
    private final String tabLabel;

    /** Value used in the API {@code horizon} field and URL query param. */
    private final String apiKey;

    ForecastHorizon(String tabLabel, String apiKey) {
        this.tabLabel = tabLabel;
        this.apiKey   = apiKey;
    }

    public String getTabLabel() { return tabLabel; }
    public String getApiKey()   { return apiKey; }

    public static ForecastHorizon fromApiKey(String key) {
        if (key == null) return TODAY;
        for (ForecastHorizon h : values()) {
            if (h.apiKey.equalsIgnoreCase(key)) return h;
        }
        return TODAY;
    }
}
