package tests;

import base.BaseTest;
import pages.CartPage;
import pages.ProductPage;
import pages.ShoesPage;
import utilities.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("Shopping Cart")
public class CartTests extends BaseTest {

    @Test(description = "TC11 - Add Dorian shoes to the cart")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate login, Accessories navigation, price sorting, product options, and add to cart.")
    public void shouldAddShoesFromAccessoriesToCart() {
        TestData data = TestData.forKey("CART_SHOES");
        ShoesPage shoesPage = new ShoesPage(driver);
        ProductPage productDetailsPage = new ProductPage(driver);
        CartPage cartPage = new CartPage(driver);

        loginAsNewShopper();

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
        SoftAssert productChecks = new SoftAssert();
        productChecks.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "Selected color should be highlighted.");
        productChecks.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "Selected size should be highlighted.");
        productChecks.assertAll();

        productDetailsPage.addToCart();
        SoftAssert cartChecks = new SoftAssert();
        cartChecks.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        cartChecks.assertTrue(
                cartPage.successMessage().contains(data.get("expectedMessage")),
                "A confirmation message should say the product was added."
        );
        cartChecks.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        cartChecks.assertAll();
    }

    @Test(description = "TC12 - Add Dorian shoes without color and size")
    @Story("Cart validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the product cannot be added to the cart until color and size are selected.")
    public void shouldShowErrorWhenColorAndSizeAreMissing() {
        TestData data = TestData.forKey("CART_MISSING_OPTIONS");
        loginAsNewShopper();
        ProductPage productDetailsPage = openDorianFromAccessories(data);

        productDetailsPage.clickAddToCart();

        List<String> messages = productDetailsPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(productDetailsPage.isProductPageOpen(), "User should stay on the product details page.");
        softly.assertFalse(messages.isEmpty(), "Required option messages should be displayed.");
        softly.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.get("expectedMessage"))),
                "Each validation message should say the option is required."
        );
        softly.assertAll();
    }

    @Test(description = "TC13 - Add Dorian shoes with size 9")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the cart shows the color and size selected on the product page.")
    public void shouldShowSelectedColorAndSizeInCart() {
        TestData data = TestData.forKey("CART_SIZE_9");
        CartPage cartPage = new CartPage(driver);
        loginAsNewShopper();
        ProductPage productDetailsPage = openDorianFromAccessories(data);

        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        SoftAssert productChecks = new SoftAssert();
        productChecks.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "Selected color should be highlighted.");
        productChecks.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "Selected size should be highlighted.");
        productChecks.assertAll();

        productDetailsPage.addToCart();
        SoftAssert cartChecks = new SoftAssert();
        cartChecks.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        cartChecks.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        cartChecks.assertTrue(cartPage.selectedOptions().contains(data.get("color")), "The cart should show the selected color.");
        cartChecks.assertTrue(cartPage.selectedOptions().contains(data.get("size")), "The cart should show the selected size.");
        cartChecks.assertAll();
    }

    @Test(description = "TC14 - Add the same shoes to the cart twice")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that adding the same shoes twice increases the cart quantity.")
    public void shouldIncreaseQuantityWhenSameShoesAreAddedTwice() {
        TestData data = TestData.forKey("CART_QTY");
        CartPage cartPage = new CartPage(driver);
        loginAsNewShopper();

        addSelectedShoesToCart(data);
        Assert.assertEquals(cartPage.quantity(), "1", "The cart quantity should be 1 after the first add.");

        addSelectedShoesToCart(data);
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        softly.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
        softly.assertEquals(cartPage.quantity(), data.get("quantity"), "The cart quantity should increase after the second add.");
        softly.assertAll();
    }

    @Test(description = "TC15 - Remove Dorian shoes from the cart")
    @Story("Shopping cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that a product added from Accessories can be removed from the shopping cart.")
    public void shouldRemoveShoesFromCart() {
        TestData data = TestData.forKey("CART_REMOVE");
        CartPage cartPage = new CartPage(driver);
        loginAsNewShopper();

        addSelectedShoesToCart(data);
        Assert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");

        cartPage.removeItem();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(cartPage.isCartEmpty(), "The shopping cart should be empty after the product is removed.");
        softly.assertTrue(
                cartPage.emptyCartMessage().contains(data.get("expectedMessage")),
                "The empty cart message should be displayed."
        );
        softly.assertAll();
    }

    private void loginAsNewShopper() {
        TestData accountData = TestData.forKey("REG_VALID");
        TestData loginData = TestData.forKey("LOGIN_VALID");
        String email = registerNewAccount(accountData);
        logout();

        homePage.openLoginPage();
        loginPage.enterEmail(email);
        loginPage.enterPassword(loginData.get("password"));
        loginPage.clickLogin();
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");
    }

    private ProductPage openDorianFromAccessories(TestData data) {
        ShoesPage shoesPage = new ShoesPage(driver);
        ProductPage productDetailsPage = new ProductPage(driver);

        homePage.hoverAccessories();
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        return productDetailsPage;
    }

    private void addSelectedShoesToCart(TestData data) {
        ProductPage productDetailsPage = openDorianFromAccessories(data);
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();
    }
}
