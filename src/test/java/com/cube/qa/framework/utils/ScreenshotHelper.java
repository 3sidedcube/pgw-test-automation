package com.cube.qa.framework.utils;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class ScreenshotHelper {

    public static String capture(WebDriver driver, String testName) {
        try {
            byte[] data = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);

            // Store under "target/screenshots"
            Path destDir = Paths.get("target", "screenshots");
            Files.createDirectories(destDir);

            String fileName = testName + ".png";
            Path img = destDir.resolve(fileName);
            Files.write(img, data);

            System.out.println("✅ Screenshot saved: " + img);
            return "screenshots/" + fileName;

        } catch (Exception e) {
            System.err.println("❌ Failed to capture screenshot: " + e.getMessage());
            return null;
        }
    }
}
