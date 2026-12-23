package pages;

import base.BasePage;
import utilities.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class CartPage extends BasePage {

    private final By pageHeading = By.cssSelector(".page-title h1, h1");
    private final By successMessage = By.cssSelector(".success-msg");
    private final By cartProductName = By.cssSelector(".cart .product-name, #shopping-cart-table .product-name, td.product-cart-info .product-name");
    private final By quantityInput = By.cssSelector("input.qty, input[title='Qty']");
    private final By itemOptions = By.cssSelector("#shopping-cart-table .item-options, .cart .item-options");
    private final By removeItemLink = By.cssSelector("a.btn-remove[title='Remove Item']");
    private final By emptyCartMessage = By.cssSelector(".cart-empty");

    public CartPage(WebDriver driver) {
        super(driver);
    }

    public void open() {
        driver.get(ConfigReader.get("baseUrl") + "checkout/cart/");
        dismissSiteOverlays();
    }

    public void emptyCart() {
        open();
        while (!driver.findElements(removeItemLink).isEmpty()) {
            int itemsBeforeRemove = driver.findElements(removeItemLink).size();
            removeItem();
            wait.until(driver -> driver.findElements(removeItemLink).size() < itemsBeforeRemove
                    || !driver.findElements(emptyCartMessage).isEmpty());
        }
    }

    public boolean isCartPageOpen() {
        try {
            return currentUrl().contains("/checkout/cart")
                    && textOf(pageHeading).equalsIgnoreCase("Shopping Cart");
        } catch (org.openqa.selenium.TimeoutException exception) {
            return false;
        }
    }

    public String successMessage() {
        waitUntilDisplayed(successMessage);
        return isDisplayed(successMessage) ? textOf(successMessage) : "";
    }

    public boolean containsProduct(String productName) {
        return driver.findElements(cartProductName).stream()
                .anyMatch(element -> element.getText().trim().equalsIgnoreCase(productName));
    }

    public String quantity() {
        return firstDisplayed(quantityInput).getAttribute("value").trim();
    }

    public String selectedOptions() {
        return firstDisplayed(itemOptions).getText().trim();
    }

    public void removeItem() {
        clickFirstDisplayed(removeItemLink);
        dismissSiteOverlays();
    }

    public boolean isCartEmpty() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(emptyCartMessage));
            return textOf(pageHeading).equalsIgnoreCase("Shopping Cart is Empty")
                    && textOf(emptyCartMessage).contains("You have no items in your shopping cart.");
        } catch (org.openqa.selenium.TimeoutException exception) {
            return false;
        }
    }

    public String emptyCartMessage() {
        return isDisplayed(emptyCartMessage) ? textOf(emptyCartMessage) : "";
    }
}
