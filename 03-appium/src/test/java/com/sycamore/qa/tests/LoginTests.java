package com.sycamore.qa.tests;

import com.sycamore.qa.pages.CatalogPage;
import com.sycamore.qa.pages.LoginPage;
import com.sycamore.qa.pages.MenuPage;
import com.sycamore.qa.utils.ConfigReader;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {

    @DataProvider(name = "validCredentials")
    public Object[][] validCredentials() {
        return new Object[][]{
                {
                        ConfigReader.getTestData("valid.username"),
                        ConfigReader.getTestData("valid.password")
                }
        };
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        return new Object[][]{
                {
                        ConfigReader.getTestData("valid.username"),
                        ConfigReader.getTestData("invalid.password"),
                        ConfigReader.getTestData("invalid.login.error")
                }
        };
    }

    @Test(dataProvider = "validCredentials", description = "Valid login redirects to the product catalog")
    public void testValidLoginSucceeds(String username, String password) {
        MenuPage menuPage = new MenuPage(driver);
        LoginPage loginPage = menuPage.navigateToLogin();
        CatalogPage catalogPage = loginPage.loginExpectSuccess(username, password);

        Assert.assertTrue(
                catalogPage.isCatalogVisible(),
                "Expected the products catalog screen to be visible after a valid login for user: " + username
        );
    }

    @Test(dataProvider = "invalidCredentials", description = "Wrong password login displays an error message")
    public void testLoginWithWrongPasswordShowsError(String username, String password, String expectedError) {
        MenuPage menuPage = new MenuPage(driver);
        LoginPage loginPage = menuPage.navigateToLogin();
        loginPage.login(username, password);

        Assert.assertTrue(
                loginPage.isErrorDisplayed(),
                "Expected an error message to be displayed when logging in with an invalid password."
        );

        String actualError = loginPage.getErrorMessage();
        Assert.assertTrue(
                actualError.contains(expectedError),
                String.format("Expected login error containing '%s', but got '%s'.", expectedError, actualError)
        );
    }
}
