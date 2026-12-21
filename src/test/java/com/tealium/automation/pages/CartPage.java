package com.tealium.automation.pages;

import com.tealium.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage extends BasePage {

    private final By pageHeading = By.cssSelector(".page-title h1, h1");
    private final By successMessage = By.cssSelector(".success-msg");
    private final By cartProductName = By.cssSelector(".cart .product-name, #shopping-cart-table .product-name, td.product-cart-info .product-name");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public boolean isCartPageOpen() {
        return currentUrl().contains("/checkout/cart")
                && textOf(pageHeading).equalsIgnoreCase("Shopping Cart");
    }

    public String successMessage() {
        return textOf(successMessage);
    }

    public boolean containsProduct(String productName) {
        return driver.findElements(cartProductName).stream()
                .anyMatch(element -> element.getText().trim().equalsIgnoreCase(productName));
    }
}
