package pages;

import base.BasePage;
import utilities.TestData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("pass");
    private final By loginButton = By.id("send2");
    private final By errorMessage = By.cssSelector(".error-msg");
    private final By validationMessages = By.cssSelector(".validation-advice");
    private final By pageHeading = By.cssSelector(".page-title h1, h1");
    private final By accountLink = By.cssSelector("a.skip-account");
    private final By loginLink = By.cssSelector("#header-account a[title='Log In'], #header-account a[href*='customer/account/login']");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void clickLogin() {
        click(loginButton);
        dismissSiteOverlays();
    }

    public void loginWithValidCredentials() {
        TestData loginData = TestData.forKey("LOGIN_VALID");
        click(accountLink);
        click(loginLink);
        dismissSiteOverlays();
        enterEmail(loginData.email());
        enterPassword(loginData.get("password"));
        clickLogin();
        wait.until(ExpectedConditions.urlContains("/customer/account"));
        wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
        dismissSiteOverlays();
    }

    public String errorMessage() {
        waitUntilDisplayed(errorMessage);
        return isDisplayed(errorMessage) ? textOf(errorMessage) : "";
    }

    public List<String> validationMessages() {
        waitUntilDisplayed(validationMessages);
        return driver.findElements(validationMessages).stream()
                .filter(element -> element.isDisplayed())
                .map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
    }

    public boolean isLoginPageOpen() {
        try {
            return currentUrl().contains("/customer/account/login")
                    && textOf(pageHeading).toLowerCase().contains("login");
        } catch (org.openqa.selenium.TimeoutException exception) {
            return false;
        }
    }
}
