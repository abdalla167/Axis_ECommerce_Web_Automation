package pages;

import base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private final By emailInput = By.id("email");
    private final By passwordInput = By.id("pass");
    private final By loginButton = By.id("send2");
    private final By errorMessage = By.cssSelector(".error-msg");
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

    public void login(String email, String password) {
        enterEmail(email);
        enterPassword(password);
        clickLogin();
    }

    public String errorMessage() {
        return textOf(errorMessage);
    }

    public boolean isLoginPageOpen() {
        return currentUrl().contains("/customer/account/login")
                && textOf(pageHeading).toLowerCase().contains("login");
    }
}
