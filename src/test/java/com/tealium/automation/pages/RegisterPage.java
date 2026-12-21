package com.tealium.automation.pages;

import com.tealium.automation.base.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;
import java.util.stream.Collectors;

public class RegisterPage extends BasePage {

    private final By firstNameInput = By.id("firstname");
    private final By lastNameInput = By.id("lastname");
    private final By emailInput = By.id("email_address");
    private final By passwordInput = By.id("password");
    private final By confirmPasswordInput = By.id("confirmation");
    private final By registerButton = By.cssSelector("button[title='Register']");
    private final By validationMessages = By.cssSelector(".validation-advice");
    private final By pageHeading = By.cssSelector(".page-title h1, h1");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void register(String firstName, String lastName, String email, String password, String confirmPassword) {
        type(firstNameInput, firstName);
        type(lastNameInput, lastName);
        type(emailInput, email);
        type(passwordInput, password);
        type(confirmPasswordInput, confirmPassword);
        click(registerButton);
        dismissSiteOverlays();
    }

    public void submitEmptyForm() {
        click(registerButton);
    }

    public List<String> validationMessages() {
        visible(validationMessages);
        return driver.findElements(validationMessages).stream()
                .filter(element -> element.isDisplayed())
                .map(element -> element.getText().trim())
                .filter(text -> !text.isEmpty())
                .collect(Collectors.toList());
    }

    public boolean isRegisterPageOpen() {
        return currentUrl().contains("/customer/account/create")
                && textOf(pageHeading).toLowerCase().contains("create an account");
    }
}
