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
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("Shopping Cart")
public class CartTests extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void setUpClass() {
        loginPage.loginWithValidCredentials();
    }

    @Override
    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        softAssert = new SoftAssert();
        cartPage.emptyCart();
        homePage.openHomePage();
    }

    @Test(priority = 1, description = "TC01 - Open Shoes from Accessories")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that hovering over Accessories and choosing Shoes opens the Shoes page.")
    public void shouldOpenShoesFromAccessories() {
        homePage.hoverAccessories();
        softAssert.assertTrue(homePage.isAccessoriesDropdownDisplayed(), "The Accessories dropdown menu should be displayed.");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        softAssert.assertTrue(shoesPage.heading().equalsIgnoreCase("Shoes"), "The Shoes page should open with the Shoes header.");
        softAssert.assertAll();
    }

    @Test(priority = 2, description = "TC02 - Sort shoes by price")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that shoes can be sorted by price from low to high.")
    public void shouldSortShoesByPriceLowToHigh() {
        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();

        shoesPage.sortByPriceLowToHigh();

        softAssert.assertTrue(shoesPage.pricesAreAscending(), "Shoes should be sorted by price from low to high.");
        softAssert.assertAll();
    }

    @Test(priority = 3, description = "TC03 - Select color and size")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that the selected color and size are highlighted on the Dorian shoes page.")
    public void shouldHighlightSelectedColorAndSize() {
        TestData data = TestData.forKey("CART_OPTIONS");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        softAssert.assertTrue(
                productDetailsPage.productName().equalsIgnoreCase(data.get("productName")),
                "The Dorian shoes details page should open."
        );

        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        softAssert.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "The selected color should be highlighted.");
        softAssert.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "The selected size should be highlighted.");
        softAssert.assertAll();
    }

    @Test(priority = 4, description = "TC04 - Add Dorian shoes to the cart")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that Dorian shoes can be added to the shopping cart.")
    public void shouldAddDorianShoesToCart() {
        TestData data = TestData.forKey("CART_ADD");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();

        softAssert.assertTrue(cartPage.isCartPageOpen(), "The shopping cart page should open.");
        softAssert.assertTrue(
                cartPage.successMessage().contains(data.expectedMessage()),
                "A confirmation message should say the product was added."
        );
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "Dorian shoes should appear in the cart.");
        softAssert.assertAll();
    }

    @Test(priority = 5, description = "TC05 - Remove Dorian shoes from the cart")
    @Story("Shopping cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that Dorian shoes can be removed from the shopping cart.")
    public void shouldRemoveDorianShoesFromCart() {
        TestData data = TestData.forKey("CART_REMOVE");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();
        Assert.assertTrue(cartPage.containsProduct(data.get("productName")), "Dorian shoes should appear in the cart before removal.");

        cartPage.removeItem();

        softAssert.assertTrue(cartPage.isCartEmpty(), "The shopping cart should be empty.");
        softAssert.assertTrue(
                cartPage.emptyCartMessage().contains(data.expectedMessage()),
                "The empty cart message should be displayed."
        );
        softAssert.assertAll();
    }

    @Test(priority = 6, description = "TC06 - Add Dorian shoes without color and size")
    @Story("Cart validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that Dorian shoes cannot be added until color and size are selected.")
    public void shouldShowErrorWhenColorAndSizeAreMissing() {
        TestData data = TestData.forKey("CART_MISSING_OPTIONS");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.clickAddToCart();

        List<String> messages = productDetailsPage.validationMessages();
        softAssert.assertTrue(productDetailsPage.isProductPageOpen(), "The user should stay on the product details page.");
        softAssert.assertFalse(messages.isEmpty(), "Required option messages should be displayed.");
        softAssert.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.expectedMessage())),
                "Each validation message should say the option is required."
        );
        softAssert.assertAll();
    }

    @Test(priority = 7, description = "TC07 - Show selected color and size in the cart")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the cart shows the color and size selected for Dorian shoes.")
    public void shouldShowSelectedColorAndSizeInCart() {
        TestData data = TestData.forKey("CART_SIZE_9");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();

        softAssert.assertTrue(cartPage.isCartPageOpen(), "The shopping cart page should open.");
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "Dorian shoes should appear in the cart.");
        softAssert.assertTrue(cartPage.selectedOptions().contains(data.get("color")), "The cart should show the selected color.");
        softAssert.assertTrue(cartPage.selectedOptions().contains(data.get("size")), "The cart should show the selected size.");
        softAssert.assertAll();
    }

    @Test(priority = 8, description = "TC08 - Increase quantity when the same shoes are added twice")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that adding the same Dorian shoes twice increases the cart quantity.")
    public void shouldIncreaseQuantityWhenSameShoesAreAddedTwice() {
        TestData data = TestData.forKey("CART_QTY");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();
        Assert.assertEquals(cartPage.quantity(), "1", "The cart quantity should be 1 after the first add.");

        homePage.openShoesFromAccessories();
        shoesPage.waitUntilOpen();
        shoesPage.openProduct(data.get("productName"));
        productDetailsPage.waitUntilOpen();
        productDetailsPage.selectColor(data.get("color"));
        productDetailsPage.selectSize(data.get("size"));
        productDetailsPage.addToCart();

        softAssert.assertTrue(cartPage.isCartPageOpen(), "The shopping cart page should open.");
        softAssert.assertTrue(cartPage.containsProduct(data.get("productName")), "Dorian shoes should appear in the cart.");
        softAssert.assertEquals(cartPage.quantity(), data.get("quantity"), "The cart quantity should be 2 after the second add.");
        softAssert.assertAll();
    }
}
