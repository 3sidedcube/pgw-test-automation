package com.cube.qa.framework.config;

import java.util.Map;

public class ConfigLoader {

    private static final Map<String, String> ENV_URLS = Map.of(
            "test",    "https://test-app.projectgroundwater.co.uk",
            "staging", "https://staging-app.projectgroundwater.co.uk",
            "prod",    "https://app.projectgroundwater.co.uk"
    );

    public static TestConfig load(String browserFromXml, String envFromXml, String widthFromXml, String heightFromXml) {
        String browser = System.getProperty("browser", browserFromXml);
        String env = System.getProperty("env", envFromXml);

        int viewportWidth = Integer.parseInt(System.getProperty("viewportWidth", widthFromXml));
        int viewportHeight = Integer.parseInt(System.getProperty("viewportHeight", heightFromXml));

        String baseUrl = ENV_URLS.getOrDefault(env, "https://app.projectgroundwater.co.uk"); // default = prod

        return new TestConfig(browser, env, viewportWidth, viewportHeight, baseUrl);
    }
}
