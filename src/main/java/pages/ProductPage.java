package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

public class ProductPage extends BasePage {

    private final By productName = By.cssSelector(".product-shop .product-name span.h1, .product-shop .product-name");
    private final By colorLabel = By.id("select_label_color");
    private final By sizeLabel = By.id("select_label_shoe_size");
    private final By addToCartButton = By.cssSelector("button.btn-cart");
    private final By validationMessages = By.cssSelector(".validation-advice");

    public ProductPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilOpen() {
        wait.until(ExpectedConditions.urlContains("/accessories/shoes/"));
        dismissSiteOverlays();
        visible(productName);
    }

    public String productName() {
        return textOf(productName);
    }

    public void selectColor(String color) {
        click(By.cssSelector("#configurable_swatch_color a[title='" + color + "']"));
        wait.until(ExpectedConditions.textToBe(colorLabel, color));
    }

    public void selectSize(String size) {
        click(By.cssSelector("#configurable_swatch_shoe_size a[title='" + size + "']"));
        wait.until(ExpectedConditions.textToBe(sizeLabel, size));
    }

    public boolean isColorSelected(String color) {
        By selectedColor = By.xpath("//ul[@id='configurable_swatch_color']/li[contains(@class,'selected')]//a[@title='" + color + "']");
        return isDisplayed(selectedColor) && color.equals(textOf(colorLabel));
    }

    public boolean isSizeSelected(String size) {
        By selectedSize = By.xpath("//ul[@id='configurable_swatch_shoe_size']/li[contains(@class,'selected')]//a[@title='" + size + "']");
        return isDisplayed(selectedSize) && size.equals(textOf(sizeLabel));
    }

    public void addToCart() {
        clickFirstDisplayed(addToCartButton);
        wait.until(ExpectedConditions.urlContains("/checkout/cart"));
        dismissSiteOverlays();
    }

    public void clickAddToCart() {
        clickFirstDisplayed(addToCartButton);
        dismissSiteOverlays();
    }

    public boolean isProductPageOpen() {
        return currentUrl().contains("/accessories/shoes/") && isDisplayed(productName);
    }

    public List<String> validationMessages() {
        waitUntilDisplayed(validationMessages);
        return driver.findElements(validationMessages).stream()
                .filter(element -> element.isDisplayed())
                .map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
    }
}
