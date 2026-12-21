package com.tealium.automation.pages;

import com.tealium.automation.base.BasePage;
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

    public void login(String email, String password) {
        type(emailInput, email);
        type(passwordInput, password);
        click(loginButton);
        dismissSiteOverlays();
    }

    public String errorMessage() {
        return textOf(errorMessage);
    }

    public boolean isLoginPageOpen() {
        return currentUrl().contains("/customer/account/login")
                && textOf(pageHeading).toLowerCase().contains("login");
    }
}
