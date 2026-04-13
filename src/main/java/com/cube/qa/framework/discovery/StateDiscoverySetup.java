package com.cube.qa.framework.discovery;

import com.cube.qa.framework.config.ConfigLoader;
import com.cube.qa.framework.config.TestConfig;
import com.cube.qa.framework.utils.WebDriverManagerFactory;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import java.util.List;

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

    @Parameters({"browser", "env", "viewportWidth", "viewportHeight"})
    @BeforeSuite(alwaysRun = true)
    public void discoverCommunityStates(
            @Optional("chrome") String browser,
            @Optional("test")   String env,
            @Optional("1920")   String viewportWidth,
            @Optional("1080")   String viewportHeight) {

        System.out.println("[DISCOVERY] ▶ Starting community state discovery  (env=" + env
                + ", browser=" + browser + ")...");

        TestConfig config = ConfigLoader.load(browser, env, viewportWidth, viewportHeight);
        WebDriver driver  = WebDriverManagerFactory.createDriver(
                config.getBrowser(), config.getViewportWidth(), config.getViewportHeight());

        try {
            StateDiscoveryService service = new StateDiscoveryService(driver);
            List<CommunityState> states   = service.discoverAll(config.getBaseUrl());
            CommunityStateRegistry.register(states);
        } finally {
            driver.quit();
        }

        System.out.println("[DISCOVERY] ✔ Discovery complete — "
                + CommunityStateRegistry.all().size() + " community states registered.");
    }
}
