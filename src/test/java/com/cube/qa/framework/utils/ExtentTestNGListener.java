package com.cube.qa.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;
import org.openqa.selenium.WebDriver;
import org.testng.*;

public class ExtentTestNGListener implements ITestListener, ISuiteListener {
    private static ExtentReports extent;
    private static ThreadLocal<ExtentTest> testThread = new ThreadLocal<>();

    @Override
    public void onStart(ISuite suite) {
        String reportFile = "target/extent-report-web.html";
        ExtentSparkReporter spark = new ExtentSparkReporter(reportFile);
        spark.config().setTheme(Theme.STANDARD);
        spark.config().setDocumentTitle("Web Test Report");
        spark.config().setReportName("Automated Web Test Results");

        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Override
    public void onFinish(ISuite suite) {
        extent.flush();
    }

    @Override
    public void onTestStart(ITestResult result) {
        String title = result.getMethod().getDescription();
        if (title == null || title.isEmpty()) {
            title = result.getMethod().getMethodName();
        }
        ExtentTest t = extent.createTest(title);
        testThread.set(t);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        testThread.get().pass("Test passed");
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        testThread.get().skip(result.getThrowable());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest t = testThread.get();
        Throwable ex = result.getThrowable();
        t.fail(ex != null ? ex.getMessage() : "Test failed");
        t.fail(ex);

        Object drvObj = result.getTestContext().getAttribute("driver");
        if (drvObj instanceof WebDriver) {
            WebDriver driver = (WebDriver) drvObj;
            String relPath = ScreenshotHelper.capture(driver, result.getMethod().getMethodName());
            if (relPath != null) {
                try {
                    t.addScreenCaptureFromPath(relPath);
                } catch (Exception ignore) {}
            }
        }
    }

    @Override public void onTestFailedButWithinSuccessPercentage(ITestResult r) {}
    @Override public void onStart(ITestContext ctx) {}
    @Override public void onFinish(ITestContext ctx) {}
}
