package com.tealium.automation.pages;

import com.tealium.automation.base.BasePage;
import com.tealium.automation.utils.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final By accountLink = By.cssSelector("a.skip-account");
    private final By registerLink = By.cssSelector("#header-account a[title='Register'], #header-account a[href*='customer/account/create']");
    private final By loginLink = By.cssSelector("#header-account a[title='Log In'], #header-account a[href*='customer/account/login']");
    private final By accessoriesMenu = By.xpath("//nav[@id='nav']//a[contains(@class,'level0') and normalize-space()='Accessories']");
    private final By shoesLink = By.xpath("//nav[@id='nav']//a[normalize-space()='Shoes']");
    private final By accessoriesDropdown = By.xpath("//nav[@id='nav']//a[contains(@class,'level0') and normalize-space()='Accessories']/following-sibling::ul");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public void openHomePage() {
        open(ConfigReader.get("baseUrl"));
    }

    public void openRegisterPage() {
        openAccountMenu();
        click(registerLink);
        dismissSiteOverlays();
    }

    public void openLoginPage() {
        openAccountMenu();
        click(loginLink);
        dismissSiteOverlays();
    }

    public void hoverAccessories() {
        hover(accessoriesMenu);
    }

    public boolean isAccessoriesDropdownDisplayed() {
        return isDisplayed(shoesLink) || isDisplayed(accessoriesDropdown);
    }

    public void openShoesFromAccessories() {
        hoverAccessories();
        click(shoesLink);
        dismissSiteOverlays();
    }

    private void openAccountMenu() {
        click(accountLink);
    }
}
