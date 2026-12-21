package com.tealium.automation.base;

import com.tealium.automation.driver.DriverFactory;
import com.tealium.automation.pages.AccountPage;
import com.tealium.automation.pages.HomePage;
import com.tealium.automation.pages.LoginPage;
import com.tealium.automation.pages.RegisterPage;
import com.tealium.automation.utils.ConfigReader;
import com.tealium.automation.utils.TestData;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

public abstract class BaseTest {

    protected WebDriver driver;
    protected HomePage homePage;
    protected RegisterPage registerPage;
    protected LoginPage loginPage;
    protected AccountPage accountPage;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        DriverFactory.startDriver();
        driver = DriverFactory.getDriver();
        homePage = new HomePage(driver);
        registerPage = new RegisterPage(driver);
        loginPage = new LoginPage(driver);
        accountPage = new AccountPage(driver);
        homePage.openHomePage();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected String registerNewAccount(TestData data) {
        String email = data.email();
        homePage.openRegisterPage();
        registerPage.register(data.get("firstName"), data.get("lastName"), email, data.get("password"), data.get("confirmPassword"));
        accountPage.waitUntilDashboardIsOpen();
        return email;
    }

    protected void logout() {
        driver.get(ConfigReader.get("baseUrl") + "customer/account/logout/");
        homePage.dismissSiteOverlays();
    }
}
