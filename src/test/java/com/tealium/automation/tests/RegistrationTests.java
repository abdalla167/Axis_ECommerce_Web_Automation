package com.tealium.automation.tests;

import com.tealium.automation.base.BaseTest;
import com.tealium.automation.utils.TestData;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

@Epic("Tealium Ecommerce Demo")
@Feature("User Registration")
public class RegistrationTests extends BaseTest {

    @Test(description = "TC01 - Register with valid credentials")
    @Story("Successful registration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Validate that a user can successfully register with valid credentials.")
    public void shouldRegisterWithValidCredentials() {
        TestData data = TestData.forKey("REG_VALID");
        String email = data.email();

        homePage.openRegisterPage();
        registerPage.register(
                data.get("firstName"),
                data.get("lastName"),
                email,
                data.get("password"),
                data.get("confirmPassword")
        );

        Assert.assertTrue(accountPage.isDashboardOpen(), "User should land on My Dashboard after registration.");
        Assert.assertTrue(accountPage.hasSuccessMessage(), "A registration success message should be displayed.");
        Assert.assertTrue(
                accountPage.successMessage().contains(data.get("expectedMessage")),
                "Success message should confirm the registration."
        );
    }

    @Test(description = "TC02 - Register with missing required fields")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error when required registration fields are missing.")
    public void shouldShowErrorWhenRequiredFieldsAreMissing() {
        TestData data = TestData.forKey("REG_MISSING");

        homePage.openRegisterPage();
        registerPage.submitEmptyForm();

        List<String> messages = registerPage.validationMessages();
        Assert.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        Assert.assertFalse(messages.isEmpty(), "Required-field messages should be displayed.");
        Assert.assertTrue(
                messages.stream().allMatch(message -> message.contains(data.get("expectedMessage"))),
                "Each validation message should say the field is required."
        );
    }

    @Test(description = "TC03 - Register with an invalid email format")
    @Story("Registration validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Validate that the application shows an error for an invalid email format.")
    public void shouldShowErrorForInvalidEmailFormat() {
        TestData data = TestData.forKey("REG_INVALID_EMAIL");

        homePage.openRegisterPage();
        registerPage.register(
                data.get("firstName"),
                data.get("lastName"),
                data.email(),
                data.get("password"),
                data.get("confirmPassword")
        );

        List<String> messages = registerPage.validationMessages();
        Assert.assertTrue(registerPage.isRegisterPageOpen(), "User should stay on the registration page.");
        Assert.assertTrue(
                messages.stream().anyMatch(message -> message.contains(data.get("expectedMessage"))),
                "An invalid email message should be displayed."
        );
    }
}
