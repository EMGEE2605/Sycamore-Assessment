package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class CartPage extends BasePage {

    private static final By PROCEED_TO_CHECKOUT_BUTTON = AppiumBy.accessibilityId("Proceed To Checkout button");

    public CartPage(AndroidDriver driver) {
        super(driver);
    }

    public CheckoutPage proceedToCheckout() {
        click(PROCEED_TO_CHECKOUT_BUTTON);
        return new CheckoutPage(driver);
    }
}
