package com.sycamore.qa.tests;

import com.sycamore.qa.pages.CartPage;
import com.sycamore.qa.pages.CatalogPage;
import com.sycamore.qa.pages.CheckoutPage;
import com.sycamore.qa.pages.LoginPage;
import com.sycamore.qa.pages.MenuPage;
import com.sycamore.qa.pages.ProductDetailsPage;
import com.sycamore.qa.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class CheckoutValidationTests extends BaseTest {

    @Test(description = "Submitting empty payment form blocks checkout and shows validation messages")
    public void testEmptyPaymentFormShowsValidationErrors() {
        // 1. Add first product to cart
        CatalogPage catalogPage = new CatalogPage(driver);
        ProductDetailsPage productDetailsPage = catalogPage.openFirstProduct();
        productDetailsPage.addToCart();

        // 2. Open cart and proceed to checkout
        MenuPage menuPage = new MenuPage(driver);
        CartPage cartPage = menuPage.openCart();
        cartPage.proceedToCheckout();

        // 3. Authenticate when prompted during checkout
        LoginPage loginPage = new LoginPage(driver);
        loginPage.login(
                ConfigReader.getTestData("valid.username"),
                ConfigReader.getTestData("valid.password")
        );

        // 4. Complete shipping address and advance to payment form
        CheckoutPage checkoutPage = new CheckoutPage(driver);
        checkoutPage.fillShippingAddressAndProceed(
                ConfigReader.getTestData("shipping.fullName"),
                ConfigReader.getTestData("shipping.address"),
                ConfigReader.getTestData("shipping.city"),
                ConfigReader.getTestData("shipping.zipCode"),
                ConfigReader.getTestData("shipping.country")
        );

        // 5. Submit empty payment form and assert checkout is blocked with validation errors
        checkoutPage.submitEmptyPaymentForm();

        Assert.assertTrue(
                checkoutPage.isPaymentFormStillDisplayed(),
                "Expected checkout to remain blocked on the payment form when submitting empty card details."
        );
        Assert.assertTrue(
                checkoutPage.isFullNameErrorVisible(),
                "Expected a validation error message for the empty cardholder full name field."
        );
        Assert.assertTrue(
                checkoutPage.isCardNumberErrorVisible(),
                "Expected a validation error message for the empty card number field."
        );
        Assert.assertTrue(
                checkoutPage.isExpirationDateErrorVisible(),
                "Expected a validation error message for the empty expiration date field."
        );
        Assert.assertTrue(
                checkoutPage.isSecurityCodeErrorVisible(),
                "Expected a validation error message for the empty security code field."
        );
    }
}
