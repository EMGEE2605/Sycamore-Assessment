package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class MenuPage extends BasePage {

    private static final By OPEN_MENU_BUTTON = AppiumBy.accessibilityId("open menu");
    private static final By LOGIN_MENU_ITEM = AppiumBy.accessibilityId("menu item log in");
    private static final By CART_BADGE_BUTTON = AppiumBy.accessibilityId("cart badge");

    public MenuPage(AndroidDriver driver) {
        super(driver);
    }

    public void openMenu() {
        click(OPEN_MENU_BUTTON);
    }

    public LoginPage navigateToLogin() {
        openMenu();
        click(LOGIN_MENU_ITEM);
        return new LoginPage(driver);
    }

    public CartPage openCart() {
        click(CART_BADGE_BUTTON);
        return new CartPage(driver);
    }
}
