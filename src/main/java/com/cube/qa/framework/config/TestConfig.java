package com.cube.qa.framework.config;

public class TestConfig {
    private final String browser;
    private final String env;
    private final int viewportWidth;
    private final int viewportHeight;
    private final String baseUrl;

    public TestConfig(String browser, String env, int viewportWidth, int viewportHeight, String baseUrl) {
        this.browser = browser;
        this.env = env;
        this.viewportWidth = viewportWidth;
        this.viewportHeight = viewportHeight;
        this.baseUrl = baseUrl;
    }

    public String getBrowser() { return browser; }
    public String getEnv() { return env; }
    public int getViewportWidth() { return viewportWidth; }
    public int getViewportHeight() { return viewportHeight; }
    public String getBaseUrl() { return  baseUrl; }
}
