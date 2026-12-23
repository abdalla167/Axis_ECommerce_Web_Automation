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

    @Test(description = "TC01 - Open Shoes from Accessories")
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

    @Test(description = "TC02 - Sort shoes by price")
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

    @Test(description = "TC03 - Select color and size")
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

    @Test(description = "TC04 - Add Dorian shoes to the cart")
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

    @Test(description = "TC05 - Remove Dorian shoes from the cart")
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
}
