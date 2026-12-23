package tests;

import base.BaseTest;
import utilities.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("User Registration")
public class RegisterTests extends BaseTest {

    @Test(description = "TC01 - Register with valid credentials")
    @Story("Successful registration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that a user can successfully register with valid credentials.")
    public void shouldRegisterWithValidCredentials() {
        TestData data = TestData.forKey("REG_VALID");
        String email = data.email();

        homePage.openRegisterPage();
        registerPage.enterFirstName(data.get("firstName"));
        registerPage.enterLastName(data.get("lastName"));
        registerPage.enterEmail(email);
        registerPage.enterPassword(data.get("password"));
        registerPage.enterConfirmPassword(data.get("confirmPassword"));
        registerPage.clickRegister();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(accountPage.isDashboardOpen(), "User should land on My Dashboard after registration.");
        softly.assertTrue(accountPage.hasSuccessMessage(), "A registration success message should be displayed.");
        softly.assertTrue(
                accountPage.successMessage().contains(data.get("expectedMessage")),
                "Success message should confirm the registration."
        );
        softly.assertAll();
    }

    @Test(description = "TC02 - Register with missing required fields")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when required registration fields are missing.")
    public void shouldShowErrorWhenRequiredFieldsAreMissing() {
        TestData data = TestData.forKey("REG_MISSING");

        homePage.openRegisterPage();
        registerPage.clickRegister();

        List<String> messages = registerPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        softly.assertFalse(messages.isEmpty(), "Required-field messages should be displayed.");
        softly.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.get("expectedMessage"))),
                "Each validation message should say the field is required."
        );
        softly.assertAll();
    }

    @Test(description = "TC03 - Register with an invalid email format")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error for an invalid email format.")
    public void shouldShowErrorForInvalidEmailFormat() {
        TestData data = TestData.forKey("REG_INVALID_EMAIL");

        homePage.openRegisterPage();
        registerPage.enterFirstName(data.get("firstName"));
        registerPage.enterLastName(data.get("lastName"));
        registerPage.enterEmail(data.email());
        registerPage.enterPassword(data.get("password"));
        registerPage.enterConfirmPassword(data.get("confirmPassword"));
        registerPage.clickRegister();

        List<String> messages = registerPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        softly.assertTrue(
                messages.stream().anyMatch(message -> message.contains(data.get("expectedMessage"))),
                "An invalid email message should be displayed."
        );
        softly.assertAll();
    }

    @Test(description = "TC04 - Register with passwords that do not match")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that registration is rejected when the password and confirm password are different.")
    public void shouldShowErrorWhenPasswordsDoNotMatch() {
        TestData data = TestData.forKey("REG_MISMATCH");

        homePage.openRegisterPage();
        registerPage.enterFirstName(data.get("firstName"));
        registerPage.enterLastName(data.get("lastName"));
        registerPage.enterEmail(data.email());
        registerPage.enterPassword(data.get("password"));
        registerPage.enterConfirmPassword(data.get("confirmPassword"));
        registerPage.clickRegister();

        List<String> messages = registerPage.validationMessages();
        SoftAssert softly = new SoftAssert();
        softly.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        softly.assertTrue(
                messages.stream().anyMatch(message -> message.contains(data.get("expectedMessage"))),
                "A password mismatch message should be displayed."
        );
        softly.assertAll();
    }

    @Test(description = "TC05 - Register with an email that already exists")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application rejects registration with an email that is already registered.")
    public void shouldShowErrorWhenEmailIsAlreadyRegistered() {
        TestData data = TestData.forKey("REG_DUPLICATE");
        String email = data.email();

        homePage.openRegisterPage();
        registerPage.enterFirstName(data.get("firstName"));
        registerPage.enterLastName(data.get("lastName"));
        registerPage.enterEmail(email);
        registerPage.enterPassword(data.get("password"));
        registerPage.enterConfirmPassword(data.get("confirmPassword"));
        registerPage.clickRegister();
        Assert.assertTrue(accountPage.isDashboardOpen(), "The first registration should create the account.");

        logout();
        homePage.openRegisterPage();
        registerPage.enterFirstName(data.get("firstName"));
        registerPage.enterLastName(data.get("lastName"));
        registerPage.enterEmail(email);
        registerPage.enterPassword(data.get("password"));
        registerPage.enterConfirmPassword(data.get("confirmPassword"));
        registerPage.clickRegister();

        SoftAssert softly = new SoftAssert();
        softly.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        softly.assertTrue(
                registerPage.errorMessage().contains(data.get("expectedMessage")),
                "A duplicate email message should be displayed."
        );
        softly.assertAll();
    }
}
