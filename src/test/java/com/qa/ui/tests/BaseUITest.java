package com.qa.ui.tests;

import com.qa.utils.DriverManager;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Base class for all UI tests.
 * Handles driver setup/teardown and automatic screenshot on failure.
 */
public abstract class BaseUITest {

    protected final Logger log = LogManager.getLogger(this.getClass());

    @BeforeMethod
    public void setUpDriver() {
        DriverManager.getDriver();
        log.info("=== Test starting ===");
    }

    @AfterMethod
    public void tearDown(ITestResult result) {
        if (result.getStatus() == ITestResult.FAILURE) {
            takeScreenshot(result.getName());
        }
        DriverManager.quitDriver();
        log.info("=== Test ended: {} ===", result.getStatus() == ITestResult.SUCCESS ? "PASS" : "FAIL");
    }

    private void takeScreenshot(String testName) {
        WebDriver driver = DriverManager.getDriver();
        if (driver instanceof TakesScreenshot) {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            try {
                String dir = "target/screenshots/";
                Files.createDirectories(Paths.get(dir));
                Files.write(Paths.get(dir + testName + "_" + System.currentTimeMillis() + ".png"), screenshot);
                log.info("Screenshot saved for failed test: {}", testName);
            } catch (IOException e) {
                log.error("Could not save screenshot", e);
            }
        }
    }
}
