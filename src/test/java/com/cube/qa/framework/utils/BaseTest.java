// BaseTest.java (simplified: use "pages.homePage()" in tests)
package com.cube.qa.framework.utils;

import com.cube.qa.framework.config.ConfigLoader;
import com.cube.qa.framework.config.TestConfig;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.annotations.*;

import java.lang.reflect.Method;

public class BaseTest {

    protected WebDriver driver;
    protected TestConfig config;

    /**
     * When {@code true} (the default) a fresh browser is created before every test
     * method and quit afterwards — full per-test isolation.
     *
     * Subclasses that manage their own browser lifecycle (e.g. via {@code @BeforeClass}
     * / {@code @AfterClass}) should set this to {@code false} so that BaseTest's
     * {@code @BeforeMethod} / {@code @AfterMethod} leave the driver alone.
     */
    protected boolean browserPerMethod = true;

    @Parameters({"browser", "env", "viewportWidth", "viewportHeight", "headless"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestContext ctx,
                      @Optional("chrome")  String browserFromXml,
                      @Optional("staging") String envFromXml,
                      @Optional("1920")    String widthFromXml,
                      @Optional("1080")    String heightFromXml,
                      @Optional("false")   String headlessFromXml,
                      Method method) {

        if (browserPerMethod) {
            config = ConfigLoader.load(browserFromXml, envFromXml, widthFromXml, heightFromXml, headlessFromXml);
            driver = WebDriverManagerFactory.createDriver(
                    config.getBrowser(), config.getViewportWidth(), config.getViewportHeight(), config.isHeadless());
            ctx.setAttribute("driver", driver);
        }

        log("▶ STARTING TEST: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (browserPerMethod && driver != null) {
            driver.quit();
        }
    }

    protected void log(String message) {
        String prefix = "[BROWSER: " + config.getBrowser().toUpperCase() +
                " | Thread-" + Thread.currentThread().getId() + "]";
        System.out.println(prefix + " " + message);
    }
}