package base;

import utilities.DriverManager;
import pages.AccountPage;
import pages.HomePage;
import pages.LoginPage;
import pages.RegisterPage;
import utilities.ConfigReader;
import utilities.TestData;
import listeners.AllureReportListener;
import listeners.TestListener;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.asserts.SoftAssert;

@Listeners({TestListener.class, AllureReportListener.class})
public abstract class BaseTest {

    protected WebDriver driver;
    protected HomePage homePage;
    protected RegisterPage registerPage;
    protected LoginPage loginPage;
    protected AccountPage accountPage;
    protected SoftAssert softAssert;

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        DriverManager.startDriver();
        driver = DriverManager.getDriver();
        homePage = new HomePage(driver);
        registerPage = new RegisterPage(driver);
        loginPage = new LoginPage(driver);
        accountPage = new AccountPage(driver);
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        softAssert = new SoftAssert();
        driver.manage().deleteAllCookies();
        driver.get(ConfigReader.get("baseUrl"));
        homePage.dismissSiteOverlays();
    }

    protected void assertAllAndContinue() {
        try {
            softAssert.assertAll();
        } finally {
            softAssert = new SoftAssert();
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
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
