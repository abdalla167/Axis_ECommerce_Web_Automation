package com.tealium.automation.listeners;

import com.tealium.automation.driver.DriverFactory;
import io.qameta.allure.Allure;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.ByteArrayInputStream;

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
            WebDriver driver = DriverFactory.getDriver();
            byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
            Allure.addAttachment(name, "image/png", new ByteArrayInputStream(screenshot), "png");
        } catch (RuntimeException ignored) {
            // The driver may already be closed if setup failed.
        }
    }
}
