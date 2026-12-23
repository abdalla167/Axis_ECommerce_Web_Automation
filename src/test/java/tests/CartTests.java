package tests;

import base.BaseTest;
import utilities.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("Shopping Cart")
public class CartTests extends BaseTest {

    @Test(description = "TC01 - Add Dorian shoes to the cart")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate login, Accessories navigation, price sorting, product options, and add to cart.")
    public void shouldAddShoesFromAccessoriesToCart() {
        TestData data = TestData.forKey("CART_SHOES");
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.login(loginData.email(), loginData.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
        cartPage.emptyCart();

        homePage.hoverAccessories();
        Assert.assertTrue(homePage.isAccessoriesDropdownDisplayed(), "Accessories dropdown menu should be displayed.");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        Assert.assertTrue(shoesPage.heading().equalsIgnoreCase("Shoes"), "User should be redirected to the Shoes page.");

        shoesPage.sortByPriceLowToHigh();
        Assert.assertTrue(shoesPage.pricesAreAscending(), "Shoes should be sorted in ascending order by price.");

        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        Assert.assertTrue(
                productDetailsPage.productName().equalsIgnoreCase(data.get("productName")),
                "User should be redirected to the Dorian shoes details page."
        );

        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        softAssert.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "Selected color should be highlighted.");
        softAssert.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "Selected size should be highlighted.");
        assertAllAndContinue();

        productDetailsPage.addToCart();
        softAssert.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        softAssert.assertTrue(
                cartPage.successMessage().contains(data.expectedMessage()),
                "A confirmation message should say the product was added."
        );
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        softAssert.assertAll();
    }

    @Test(description = "TC02 - Add Dorian shoes without color and size")
    @Story("Cart validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the product cannot be added to the cart until color and size are selected.")
    public void shouldShowErrorWhenColorAndSizeAreMissing() {
        TestData data = TestData.forKey("CART_MISSING_OPTIONS");
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.login(loginData.email(), loginData.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
        cartPage.emptyCart();

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();

        productDetailsPage.clickAddToCart();

        List<String> messages = productDetailsPage.validationMessages();
        softAssert.assertTrue(productDetailsPage.isProductPageOpen(), "User should stay on the product details page.");
        softAssert.assertFalse(messages.isEmpty(), "Required option messages should be displayed.");
        softAssert.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.expectedMessage())),
                "Each validation message should say the option is required."
        );
        softAssert.assertAll();
    }

    @Test(description = "TC03 - Add Dorian shoes with size 9")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the cart shows the color and size selected on the product page.")
    public void shouldShowSelectedColorAndSizeInCart() {
        TestData data = TestData.forKey("CART_SIZE_9");
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.login(loginData.email(), loginData.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
        cartPage.emptyCart();

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();

        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        softAssert.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "Selected color should be highlighted.");
        softAssert.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "Selected size should be highlighted.");
        assertAllAndContinue();

        productDetailsPage.addToCart();
        softAssert.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        softAssert.assertTrue(cartPage.selectedOptions().contains(data.get("color")), "The cart should show the selected color.");
        softAssert.assertTrue(cartPage.selectedOptions().contains(data.get("size")), "The cart should show the selected size.");
        softAssert.assertAll();
    }

    @Test(description = "TC04 - Add the same shoes to the cart twice")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that adding the same shoes twice increases the cart quantity.")
    public void shouldIncreaseQuantityWhenSameShoesAreAddedTwice() {
        TestData data = TestData.forKey("CART_QTY");
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.login(loginData.email(), loginData.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
        cartPage.emptyCart();

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();
        Assert.assertEquals(cartPage.quantity(), "1", "The cart quantity should be 1 after the first add.");

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();

        softAssert.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        softAssert.assertEquals(cartPage.quantity(), data.get("quantity"), "The cart quantity should increase after the second add.");
        softAssert.assertAll();
    }

    @Test(description = "TC05 - Remove Dorian shoes from the cart")
    @Story("Shopping cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that a product added from Accessories can be removed from the shopping cart.")
    public void shouldRemoveShoesFromCart() {
        TestData data = TestData.forKey("CART_REMOVE");
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.login(loginData.email(), loginData.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
        cartPage.emptyCart();

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();
        Assert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");

        cartPage.removeItem();

        softAssert.assertTrue(cartPage.isCartEmpty(), "The shopping cart should be empty after the product is removed.");
        softAssert.assertTrue(
                cartPage.emptyCartMessage().contains(data.expectedMessage()),
                "The empty cart message should be displayed."
        );
        softAssert.assertAll();
    }
}
