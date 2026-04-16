package com.cube.qa.framework.discovery;

import com.cube.qa.framework.config.ConfigLoader;
import com.cube.qa.framework.config.TestConfig;
import com.cube.qa.framework.utils.WebDriverManagerFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * TestNG {@code @BeforeSuite} hook that runs community state discovery
 * before ANY test in the suite executes.
 *
 * It creates its own short-lived WebDriver, visits communities 1–7,
 * and populates {@link CommunityStateRegistry}. State-dependent test
 * classes then call {@code CommunityStateRegistry.require*()} to obtain
 * the right community ID for each test, receiving a SkipException if
 * the required state is not available on the current environment.
 *
 * Add this class to testng.xml alongside the test classes:
 * <pre>{@code <class name="com.cube.qa.framework.discovery.StateDiscoverySetup"/>}</pre>
 */
public class StateDiscoverySetup {

    @Parameters({"browser", "env", "viewportWidth", "viewportHeight", "headless"})
    @BeforeSuite(alwaysRun = true)
    public void discoverCommunityStates(
            @Optional("chrome") String browser,
            @Optional("test")   String env,
            @Optional("1920")   String viewportWidth,
            @Optional("1080")   String viewportHeight,
            @Optional("false")  String headless) {

        System.out.println("[DISCOVERY] ▶ Starting community state discovery  (env=" + env
                + ", browser=" + browser + ", headless=" + headless + ")...");

        TestConfig config = ConfigLoader.load(browser, env, viewportWidth, viewportHeight, headless);
        WebDriver driver  = WebDriverManagerFactory.createDriver(
                config.getBrowser(), config.getViewportWidth(), config.getViewportHeight(), config.isHeadless());

        List<CommunityState> states;
        try {
            StateDiscoveryService service = new StateDiscoveryService(driver);
            states = service.discoverAll(config.getBaseUrl());
        } finally {
            driver.quit();
        }

        System.out.println("[DISCOVERY] ✔ Browser discovery complete — "
                + states.size() + " community states discovered.");

        // ── API-based MET Office alerts discovery (no browser needed) ─────────
        System.out.println("[MET-ALERTS] ▶ Fetching MET Office alerts from API ("
                + config.getApiBaseUrl() + ")...");
        MetAlertsDiscoveryService metService = new MetAlertsDiscoveryService(config.getApiBaseUrl());
        Map<Integer, List<MetAlertType>> metAlertsMap = metService.discoverAll();

        // Merge API-sourced MET alerts into the browser-discovered states
        List<CommunityState> mergedStates = states.stream()
                .map(s -> s.withMetAlerts(
                        metAlertsMap.getOrDefault(s.getCommunityId(), List.of())))
                .collect(Collectors.toList());

        CommunityStateRegistry.register(mergedStates);
        System.out.println("[MET-ALERTS] ✔ MET alerts merged — registry updated.");

        // ── API-based predictions discovery (no browser needed) ───────────────
        System.out.println("[PREDICTIONS] ▶ Fetching predictions from API ("
                + config.getApiBaseUrl() + ")...");
        PredictionsDiscoveryService predictionsService =
                new PredictionsDiscoveryService(config.getApiBaseUrl());
        List<CommunityPrediction> predictions =
                predictionsService.discoverAll();
        PredictionsRegistry.register(predictions);
        System.out.println("[PREDICTIONS] ✔ Predictions discovery complete — "
                + PredictionsRegistry.all().size() + " records registered.");
    }
}
