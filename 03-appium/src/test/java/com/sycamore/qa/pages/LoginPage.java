package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = AppiumBy.accessibilityId("Username input field");
    private static final By PASSWORD_INPUT = AppiumBy.accessibilityId("Password input field");
    private static final By LOGIN_BUTTON = AppiumBy.accessibilityId("Login button");
    private static final By GENERIC_ERROR_MESSAGE = AppiumBy.accessibilityId("generic-error-message");

    public LoginPage(AndroidDriver driver) {
        super(driver);
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }

    public CatalogPage loginExpectSuccess(String username, String password) {
        login(username, password);
        return new CatalogPage(driver);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(GENERIC_ERROR_MESSAGE);
    }

    public String getErrorMessage() {
        return getText(GENERIC_ERROR_MESSAGE);
    }
}
