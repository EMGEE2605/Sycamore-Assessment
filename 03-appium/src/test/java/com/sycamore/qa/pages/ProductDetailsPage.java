package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class ProductDetailsPage extends BasePage {

    private static final By ADD_TO_CART_BUTTON = AppiumBy.accessibilityId("Add To Cart button");

    public ProductDetailsPage(AndroidDriver driver) {
        super(driver);
    }

    public void addToCart() {
        click(ADD_TO_CART_BUTTON);
    }
}
