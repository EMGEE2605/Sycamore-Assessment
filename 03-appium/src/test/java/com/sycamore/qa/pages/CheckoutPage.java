package com.sycamore.qa.pages;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.openqa.selenium.By;

public class CheckoutPage extends BasePage {

    // Shipping address screen
    private static final By FULL_NAME_INPUT = AppiumBy.accessibilityId("Full Name* input field");
    private static final By ADDRESS_LINE_1_INPUT = AppiumBy.accessibilityId("Address Line 1* input field");
    private static final By CITY_INPUT = AppiumBy.accessibilityId("City* input field");
    private static final By ZIP_CODE_INPUT = AppiumBy.accessibilityId("Zip Code* input field");
    private static final By COUNTRY_INPUT = AppiumBy.accessibilityId("Country* input field");
    private static final By TO_PAYMENT_BUTTON = AppiumBy.accessibilityId("To Payment button");

    // Payment method screen
    private static final By CARD_NUMBER_INPUT = AppiumBy.accessibilityId("Card Number* input field");
    private static final By EXPIRATION_DATE_INPUT = AppiumBy.accessibilityId("Expiration Date* input field");
    private static final By SECURITY_CODE_INPUT = AppiumBy.accessibilityId("Security Code* input field");
    private static final By REVIEW_ORDER_BUTTON = AppiumBy.accessibilityId("Review Order button");

    // Validation messages
    private static final By FULL_NAME_ERROR = AppiumBy.accessibilityId("Full Name*-error-message");
    private static final By CARD_NUMBER_ERROR = AppiumBy.accessibilityId("Card Number*-error-message");
    private static final By EXPIRATION_DATE_ERROR = AppiumBy.accessibilityId("Expiration Date*-error-message");
    private static final By SECURITY_CODE_ERROR = AppiumBy.accessibilityId("Security Code*-error-message");

    public CheckoutPage(AndroidDriver driver) {
        super(driver);
    }

    public void fillShippingAddressAndProceed(
            String fullName,
            String address,
            String city,
            String zipCode,
            String country
    ) {
        type(FULL_NAME_INPUT, fullName);
        type(ADDRESS_LINE_1_INPUT, address);
        type(CITY_INPUT, city);
        type(ZIP_CODE_INPUT, zipCode);
        type(COUNTRY_INPUT, country);
        click(TO_PAYMENT_BUTTON);
    }

    public void submitEmptyPaymentForm() {
        waitForVisible(CARD_NUMBER_INPUT);
        click(REVIEW_ORDER_BUTTON);
    }

    public void submitPaymentForm(String cardholderName, String cardNumber, String expiry, String cvv) {
        type(FULL_NAME_INPUT, cardholderName);
        type(CARD_NUMBER_INPUT, cardNumber);
        type(EXPIRATION_DATE_INPUT, expiry);
        type(SECURITY_CODE_INPUT, cvv);
        click(REVIEW_ORDER_BUTTON);
    }

    public boolean isPaymentFormStillDisplayed() {
        return isDisplayed(REVIEW_ORDER_BUTTON);
    }

    public boolean isFullNameErrorVisible() {
        return isDisplayed(FULL_NAME_ERROR);
    }

    public boolean isCardNumberErrorVisible() {
        return isDisplayed(CARD_NUMBER_ERROR);
    }

    public boolean isExpirationDateErrorVisible() {
        return isDisplayed(EXPIRATION_DATE_ERROR);
    }

    public boolean isSecurityCodeErrorVisible() {
        return isDisplayed(SECURITY_CODE_ERROR);
    }

    public String getCardNumberErrorText() {
        return getText(CARD_NUMBER_ERROR);
    }
}
