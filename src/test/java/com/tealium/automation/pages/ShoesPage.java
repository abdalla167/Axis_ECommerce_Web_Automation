package com.tealium.automation.pages;

import com.tealium.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public class ShoesPage extends BasePage {

    private final By pageHeading = By.cssSelector(".page-title h1, .category-title h1, h1");
    private final By sortDropdown = By.cssSelector("select[title='Sort By']");
    private final By sortDirectionSwitcher = By.cssSelector("a.sort-by-switcher");
    private final By productItems = By.cssSelector("ul.products-grid > li.item, ul.products-list > li.item");

    public ShoesPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilOpen() {
        wait.until(ExpectedConditions.urlContains("/accessories/shoes"));
        dismissSiteOverlays();
        visible(pageHeading);
    }

    public String heading() {
        return textOf(pageHeading);
    }

    public void sortByPriceLowToHigh() {
        selectByVisibleText(sortDropdown, "Price");
        wait.until(ExpectedConditions.urlContains("order=price"));
        dismissSiteOverlays();
        WebElement switcher = visible(sortDirectionSwitcher);
        String title = switcher.getAttribute("title");
        if (title != null && title.toLowerCase().contains("ascending")) {
            click(sortDirectionSwitcher);
            wait.until(ExpectedConditions.urlContains("dir=asc"));
            dismissSiteOverlays();
        }
        wait.until(ExpectedConditions.urlContains("dir=asc"));
    }

    public List<Double> productPrices() {
        visible(productItems);
        List<Double> prices = new ArrayList<>();
        for (WebElement item : driver.findElements(productItems)) {
            String priceText = item.findElement(By.cssSelector(".price")).getText();
            prices.add(parsePrice(priceText));
        }
        return prices;
    }

    public boolean pricesAreAscending() {
        List<Double> prices = productPrices();
        for (int index = 1; index < prices.size(); index++) {
            if (prices.get(index) < prices.get(index - 1)) {
                return false;
            }
        }
        return prices.size() > 1;
    }

    public void openProduct(String productName) {
        By productLink = By.xpath("//h2[contains(@class,'product-name')]/a[contains(normalize-space(),'" + productName + "')]");
        click(productLink);
        dismissSiteOverlays();
    }

    private double parsePrice(String priceText) {
        String numeric = priceText.replaceAll("[^0-9.]", "");
        return Double.parseDouble(numeric);
    }
}
