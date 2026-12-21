package com.tealium.automation.tests;

import com.tealium.automation.base.BaseTest;
import com.tealium.automation.pages.CartPage;
import com.tealium.automation.pages.ProductDetailsPage;
import com.tealium.automation.pages.ShoesPage;
import com.tealium.automation.utils.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

@Epic("Tealium Ecommerce Demo")
@Feature("Shopping Cart")
public class ShoppingCartTests extends BaseTest {

    @Test(description = "TC06 - Add Dorian shoes to the cart")
    @Story("Add product from Accessories to Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate login, Accessories navigation, price sorting, product options, and add to cart.")
    public void shouldAddShoesFromAccessoriesToCart() {
        TestData data = TestData.forKey("CART_SHOES");
        ShoesPage shoesPage = new ShoesPage(driver);
        ProductDetailsPage productDetailsPage = new ProductDetailsPage(driver);
        CartPage cartPage = new CartPage(driver);

        String email = registerNewAccount(data);
        logout();

        homePage.openLoginPage();
        loginPage.login(email, data.get("password"));
        Assert.assertTrue(accountPage.isDashboardOpen(), "User should be logged in and redirected to My Dashboard.");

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
        Assert.assertTrue(productDetailsPage.isColorSelected(data.get("color")), "Selected color should be highlighted.");
        Assert.assertTrue(productDetailsPage.isSizeSelected(data.get("size")), "Selected size should be highlighted.");

        productDetailsPage.addToCart();
        Assert.assertTrue(cartPage.isCartPageOpen(), "User should be redirected to the shopping cart.");
        Assert.assertTrue(
                cartPage.successMessage().contains(data.get("expectedMessage")),
                "A confirmation message should say the product was added."
        );
        Assert.assertTrue(cartPage.containsProduct(data.get("productName")), "The selected product should appear in the cart.");
    }
}
