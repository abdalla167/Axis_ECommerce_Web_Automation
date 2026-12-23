package tests;

import base.BaseTest;
import utilities.ConfigReader;
import utilities.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("User Login")
public class LoginTests extends BaseTest {

    @BeforeClass(alwaysRun = true)
    public void prepareLoginAccount() {
        TestData loginData = TestData.forKey("LOGIN_VALID");

        driver.get(ConfigReader.get("baseUrl"));
        homePage.dismissSiteOverlays();
        if (canLogin(loginData)) {
            logout();
            return;
        }

        homePage.openRegisterPage();
        registerPage.register(
                loginData.get("firstName"),
                loginData.get("lastName"),
                loginData.email(),
                loginData.get("password"),
                loginData.get("password")
        );
        if (!accountPage.isDashboardOpen() && !canLogin(loginData)) {
            throw new IllegalStateException("The login account from the Login sheet could not be prepared.");
        }
        logout();
    }

    @Test(description = "TC01 - Log in with valid credentials")
    @Story("Successful login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that a user can log in with valid credentials.")
    public void shouldLoginWithValidCredentials() {
        TestData loginData = TestData.forKey("LOGIN_VALID");

        homePage.openLoginPage();
        loginPage.enterEmail(loginData.email());
        loginPage.enterPassword(loginData.get("password"));
        loginPage.clickLogin();

        softAssert.assertTrue(accountPage.isDashboardOpen(), "User should be redirected to My Dashboard after login.");
        softAssert.assertTrue(
                accountPage.welcomeMessage().toLowerCase().contains(loginData.get("firstName").toLowerCase()),
                "The welcome message should include the logged-in user's name."
        );
        softAssert.assertAll();
    }

    @Test(description = "TC02 - Log in with an invalid password")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error for an invalid login attempt.")
    public void shouldShowErrorForInvalidLogin() {
        TestData invalidData = TestData.forKey("LOGIN_INVALID");

        homePage.openLoginPage();
        loginPage.enterEmail(invalidData.email());
        loginPage.enterPassword(invalidData.get("password"));
        loginPage.clickLogin();

        softAssert.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softAssert.assertTrue(
                loginPage.errorMessage().contains(invalidData.expectedMessage()),
                "An invalid login message should be displayed."
        );
        softAssert.assertAll();
    }

    @Test(description = "TC03 - Log in with empty email and password")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when login fields are empty.")
    public void shouldShowErrorWhenLoginFieldsAreEmpty() {
        TestData data = TestData.forKey("LOGIN_EMPTY");

        homePage.openLoginPage();
        loginPage.clickLogin();

        List<String> messages = loginPage.validationMessages();
        softAssert.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softAssert.assertFalse(messages.isEmpty(), "Required-field messages should be displayed.");
        softAssert.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.expectedMessage())),
                "Each validation message should say the field is required."
        );
        softAssert.assertAll();
    }

    @Test(description = "TC04 - Log in with an invalid email format")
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
        softAssert.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softAssert.assertTrue(
                messages.stream().anyMatch(message -> message.contains(data.expectedMessage())),
                "An invalid email message should be displayed."
        );
        softAssert.assertAll();
    }

    @Test(description = "TC05 - Log in with an unregistered email")
    @Story("Login validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when the email is not registered.")
    public void shouldShowErrorForUnregisteredEmail() {
        TestData data = TestData.forKey("LOGIN_UNKNOWN");

        homePage.openLoginPage();
        loginPage.enterEmail(data.email());
        loginPage.enterPassword(data.get("password"));
        loginPage.clickLogin();

        softAssert.assertTrue(loginPage.isLoginPageOpen(), "User should stay on the Login page.");
        softAssert.assertTrue(
                loginPage.errorMessage().contains(data.expectedMessage()),
                "An invalid login message should be displayed."
        );
        softAssert.assertAll();
    }

    private boolean canLogin(TestData loginData) {
        homePage.openLoginPage();
        loginPage.enterEmail(loginData.email());
        loginPage.enterPassword(loginData.get("password"));
        loginPage.clickLogin();
        return accountPage.isDashboardOpen();
    }
}
