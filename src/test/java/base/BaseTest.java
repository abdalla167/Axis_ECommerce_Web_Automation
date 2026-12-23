package base;

import utilities.DriverManager;
import pages.AccountPage;
import pages.CartPage;
import pages.HomePage;
import pages.LoginPage;
import pages.ProductPage;
import pages.RegisterPage;
import pages.ShoesPage;
import utilities.ConfigReader;
import io.qameta.allure.Allure;
import listeners.AllureReportListener;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.IHookCallBack;
import org.testng.IHookable;
import org.testng.ITestResult;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.asserts.SoftAssert;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Listeners(AllureReportListener.class)
public abstract class BaseTest implements IHookable {

    protected WebDriver driver;
    protected HomePage homePage;
    protected RegisterPage registerPage;
    protected LoginPage loginPage;
    protected AccountPage accountPage;
    protected ShoesPage shoesPage;
    protected ProductPage productDetailsPage;
    protected CartPage cartPage;
    protected SoftAssert softAssert;

    @BeforeClass(alwaysRun = true)
    public void startBrowser() {
        DriverManager.startDriver();
        driver = DriverManager.getDriver();
        homePage = new HomePage(driver);
        registerPage = new RegisterPage(driver);
        loginPage = new LoginPage(driver);
        accountPage = new AccountPage(driver);
        shoesPage = new ShoesPage(driver);
        productDetailsPage = new ProductPage(driver);
        cartPage = new CartPage(driver);
        driver.get(ConfigReader.get("baseUrl"));
        homePage.dismissSiteOverlays();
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

    @Override
    public void run(IHookCallBack callBack, ITestResult testResult) {
        callBack.runTestMethod(testResult);
        attachScreenshot(testResult);
    }

    private void attachScreenshot(ITestResult result) {
        if (driver == null) {
            return;
        }
        String name = result.getThrowable() == null ? "Success screenshot" : "Failure screenshot";
        try {
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), "png");
            Path screenshotsDir = Path.of("screenshots");
            Files.createDirectories(screenshotsDir);
            String fileName = name.replace(' ', '-').toLowerCase() + "-" + System.currentTimeMillis() + ".png";
            Files.write(screenshotsDir.resolve(fileName), screenshot);
        } catch (RuntimeException | IOException ignored) {
            // A missing screenshot should not hide the test result.
        }
    }

    @AfterClass(alwaysRun = true)
    public void tearDown() {
        DriverManager.quitDriver();
    }

    protected void logout() {
        driver.get(ConfigReader.get("baseUrl") + "customer/account/logout/");
        homePage.dismissSiteOverlays();
    }
}
