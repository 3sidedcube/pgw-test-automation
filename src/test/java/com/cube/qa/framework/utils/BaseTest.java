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

    @Parameters({"browser", "env", "viewportWidth", "viewportHeight"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(ITestContext ctx,
                      @Optional("chrome") String browserFromXml,
                      @Optional("staging") String envFromXml,
                      @Optional("1920") String widthFromXml,
                      @Optional("1080") String heightFromXml,
                      Method method) {

        config = ConfigLoader.load(browserFromXml, envFromXml, widthFromXml, heightFromXml);
        driver = WebDriverManagerFactory.createDriver(config.getBrowser(), config.getViewportWidth(), config.getViewportHeight());

        ctx.setAttribute("driver", driver);

        log("▶ STARTING TEST: " + method.getName());
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected void log(String message) {
        String prefix = "[BROWSER: " + config.getBrowser().toUpperCase() +
                " | Thread-" + Thread.currentThread().getId() + "]";
        System.out.println(prefix + " " + message);
    }
}