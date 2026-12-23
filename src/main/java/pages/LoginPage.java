package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("pass");
    private final By loginButton = By.id("send2");
    private final By errorMessage = By.cssSelector(".error-msg");
    private final By validationMessages = By.cssSelector(".validation-advice");
    private final By pageHeading = By.cssSelector(".page-title h1, h1");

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

    public void loginWithValidCredentials(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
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
