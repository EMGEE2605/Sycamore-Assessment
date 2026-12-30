package com.sycamore.qa.tests;

import com.sycamore.qa.utils.ConfigReader;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import java.net.MalformedURLException;
import java.net.URL;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Manages Appium AndroidDriver lifecycle before and after each test method.
 */
public abstract class BaseTest {

    protected AndroidDriver driver;

    @BeforeMethod(alwaysRun = true)
    public void setUp() throws MalformedURLException {
        String configuredAppPath = ConfigReader.getConfig("app.path");
        Path resolvedAppPath = Paths.get(configuredAppPath).toAbsolutePath();

        UiAutomator2Options options = new UiAutomator2Options()
                .setPlatformName(ConfigReader.getConfig("platform.name"))
                .setAutomationName(ConfigReader.getConfig("automation.name"))
                .setDeviceName(ConfigReader.getConfig("device.name"))
                .setApp(resolvedAppPath.toString())
                .setAppPackage(ConfigReader.getConfig("app.package"))
                .setAppActivity(ConfigReader.getConfig("app.activity"))
                .setAutoGrantPermissions(true)
                .setNoReset(false);

        URL serverUrl = new URL(ConfigReader.getConfig("appium.server.url"));
        driver = new AndroidDriver(serverUrl, options);
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
