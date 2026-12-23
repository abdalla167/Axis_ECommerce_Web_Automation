package tests;

import base.BaseTest;
import utilities.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("User Login")
public class LoginTests extends BaseTest {

    @Test(description = "TC06 - Log in with valid credentials")
    @Story("Successful login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that a user can log in with valid credentials.")
    public void shouldLoginWithValidCredentials() {
        TestData accountData = TestData.forKey("REG_VALID");
        TestData loginData = TestData.forKey("LOGIN_VALID");
        String email = registerNewAccount(accountData);
        logout();

        homePage.openLoginPage();
        loginPage.enterEmail(email);
        loginPage.enterPassword(loginData.get("password"));
        loginPage.clickLogin();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(accountPage.isDashboardOpen(), "User should be redirected to My Dashboard after login.");
        softly.assertTrue(
                accountPage.welcomeMessage().toLowerCase().contains(accountData.get("firstName").toLowerCase()),
                "The welcome message should include the logged-in user's name."
        );
        softly.assertAll();
    }

    @Test(description = "TC07 - Log in with an invalid password")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error for an invalid login attempt.")
    public void shouldShowErrorForInvalidLogin() {
        TestData accountData = TestData.forKey("REG_VALID");
        TestData invalidData = TestData.forKey("LOGIN_INVALID");
        String email = registerNewAccount(accountData);
        logout();

        homePage.openLoginPage();
        loginPage.enterEmail(email);
        loginPage.enterPassword(invalidData.get("password"));
        loginPage.clickLogin();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softly.assertTrue(
                loginPage.errorMessage().contains(invalidData.get("expectedMessage")),
                "An invalid login message should be displayed."
        );
        softly.assertAll();
    }

    @Test(description = "TC08 - Log in with empty email and password")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when login fields are empty.")
    public void shouldShowErrorWhenLoginFieldsAreEmpty() {
        TestData data = TestData.forKey("LOGIN_EMPTY");

        homePage.openLoginPage();
        loginPage.clickLogin();

        List<String> messages = loginPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softly.assertFalse(messages.isEmpty(), "Required-field messages should be displayed.");
        softly.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.get("expectedMessage"))),
                "Each validation message should say the field is required."
        );
        softly.assertAll();
    }

    @Test(description = "TC09 - Log in with an invalid email format")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when the login email format is invalid.")
    public void shouldShowErrorForInvalidLoginEmail() {
        TestData data = TestData.forKey("LOGIN_INVALID_EMAIL");

        homePage.openLoginPage();
        loginPage.enterEmail(data.email());
        loginPage.enterPassword(data.get("password"));
        loginPage.clickLogin();

        List<String> messages = loginPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softly.assertTrue(
                messages.stream().anyMatch(message -> message.contains(data.get("expectedMessage"))),
                "An invalid email message should be displayed."
        );
        softly.assertAll();
    }

    @Test(description = "TC10 - Log in with an unregistered email")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when the email is not registered.")
    public void shouldShowErrorForUnregisteredEmail() {
        TestData data = TestData.forKey("LOGIN_UNKNOWN");

        homePage.openLoginPage();
        loginPage.enterEmail(data.email());
        loginPage.enterPassword(data.get("password"));
        loginPage.clickLogin();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softly.assertTrue(
                loginPage.errorMessage().contains(data.get("expectedMessage")),
                "An invalid login message should be displayed."
        );
        softly.assertAll();
    }
}
