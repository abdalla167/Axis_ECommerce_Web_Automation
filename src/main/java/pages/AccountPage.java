package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AccountPage extends BasePage {

    private final By dashboardHeading = By.cssSelector(".page-title h1, h1");
    private final By successMessage = By.cssSelector(".success-msg");
    private final By welcomeMessage = By.cssSelector(".welcome-msg");

    public AccountPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilDashboardIsOpen() {
        wait.until(ExpectedConditions.urlContains("/customer/account"));
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        dismissSiteOverlays();
        visible(dashboardHeading);
    }

    public boolean isDashboardOpen() {
        try {
            waitUntilDashboardIsOpen();
            return textOf(dashboardHeading).equalsIgnoreCase("My Dashboard");
        } catch (TimeoutException exception) {
            return false;
        }
    }

    public String successMessage() {
        return hasSuccessMessage() ? textOf(successMessage) : "";
    }

    public boolean hasSuccessMessage() {
        waitUntilDisplayed(successMessage);
        return isDisplayed(successMessage);
    }

    public String welcomeMessage() {
        return isDisplayed(welcomeMessage) ? textOf(welcomeMessage) : "";
    }
}
