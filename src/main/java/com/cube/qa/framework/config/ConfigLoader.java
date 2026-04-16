package com.cube.qa.framework.config;

import java.util.Map;

public class ConfigLoader {

    private static final Map<String, String> ENV_URLS = Map.of(
            "test",    "https://test-app.projectgroundwater.co.uk",
            "staging", "https://staging-app.projectgroundwater.co.uk",
            "prod",    "https://app.projectgroundwater.co.uk"
    );

    /**
     * API base URLs per environment.
     * The prod URL is a placeholder — update when known.
     */
    private static final Map<String, String> API_URLS = Map.of(
            "test",    "https://test.project-groundwater-api.com",
            "staging", "https://staging.project-groundwater-api.com",
            "prod",    "https://prod.project-groundwater-api.com" // TODO: confirm prod API URL
    );

    public static TestConfig load(String browserFromXml, String envFromXml, String widthFromXml,
                                  String heightFromXml) {
        return load(browserFromXml, envFromXml, widthFromXml, heightFromXml, "false");
    }

    public static TestConfig load(String browserFromXml, String envFromXml, String widthFromXml,
                                  String heightFromXml, String headlessFromXml) {
        String browser  = System.getProperty("browser",  browserFromXml);
        String env      = System.getProperty("env",      envFromXml);
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", headlessFromXml));

        int viewportWidth  = Integer.parseInt(System.getProperty("viewportWidth",  widthFromXml));
        int viewportHeight = Integer.parseInt(System.getProperty("viewportHeight", heightFromXml));

        String baseUrl    = ENV_URLS.getOrDefault(env, "https://app.projectgroundwater.co.uk");
        String apiBaseUrl = API_URLS.getOrDefault(env, "https://prod.project-groundwater-api.com");

        return new TestConfig(browser, env, viewportWidth, viewportHeight, baseUrl, apiBaseUrl, headless);
    }
}
