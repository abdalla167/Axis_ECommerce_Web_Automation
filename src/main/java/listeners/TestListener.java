package listeners;

import utilities.DriverManager;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class TestListener implements ITestListener {

    @Override
    public void onTestFailure(ITestResult result) {
        attachScreenshot("Failure screenshot");
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        attachScreenshot("Success screenshot");
    }

    private void attachScreenshot(String name) {
        try {
            WebDriver driver = DriverManager.getDriver();
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), "png");
            Path screenshotsDir = Path.of("screenshots");
            Files.createDirectories(screenshotsDir);
            String fileName = name.replace(' ', '-').toLowerCase() + "-" + System.currentTimeMillis() + ".png";
            Files.write(screenshotsDir.resolve(fileName), screenshot);
        } catch (RuntimeException | IOException ignored) {
            // The driver may already be closed if setup failed.
        }
    }
}
