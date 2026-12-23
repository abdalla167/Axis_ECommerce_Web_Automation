package pages;

import base.BasePage;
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
    private final By errorMessage = By.cssSelector(".error-msg");
    private final By pageHeading = By.cssSelector(".page-title h1, h1");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public void enterFirstName(String firstName) {
        type(firstNameInput, firstName);
    }

    public void enterLastName(String lastName) {
        type(lastNameInput, lastName);
    }

    public void enterEmail(String email) {
        type(emailInput, email);
    }

    public void enterPassword(String password) {
        type(passwordInput, password);
    }

    public void enterConfirmPassword(String confirmPassword) {
        type(confirmPasswordInput, confirmPassword);
    }

    public void clickRegister() {
        click(registerButton);
        dismissSiteOverlays();
    }

    public void register(String firstName, String lastName, String email, String password, String confirmPassword) {
        enterFirstName(firstName);
        enterLastName(lastName);
        enterEmail(email);
        enterPassword(password);
        enterConfirmPassword(confirmPassword);
        clickRegister();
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

    public boolean isRegisterPageOpen() {
        try {
            return currentUrl().contains("/customer/account/create")
                    && textOf(pageHeading).toLowerCase().contains("create an account");
        } catch (org.openqa.selenium.TimeoutException exception) {
            return false;
        }
    }
}
