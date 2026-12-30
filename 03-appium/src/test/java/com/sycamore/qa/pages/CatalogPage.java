package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class CatalogPage extends BasePage {

    private static final By PRODUCTS_SCREEN = AppiumBy.accessibilityId("products screen");
    private static final By FIRST_STORE_ITEM = AppiumBy.accessibilityId("store item");

    public CatalogPage(AndroidDriver driver) {
        super(driver);
    }

    public boolean isCatalogVisible() {
        return isDisplayed(PRODUCTS_SCREEN);
    }

    public ProductDetailsPage openFirstProduct() {
        waitForVisible(PRODUCTS_SCREEN);
        click(FIRST_STORE_ITEM);
        return new ProductDetailsPage(driver);
    }
}
