package base;

import utilities.ConfigReader;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public abstract class BasePage {

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(ConfigReader.getInt("explicitWaitSeconds")));
    }

    public void open(String url) {
        driver.get(url);
        dismissSiteOverlays();
    }

    public void dismissSiteOverlays() {
        try {
            ((JavascriptExecutor) driver).executeScript(
                    "var prompt = document.querySelector('.privacy_prompt');"
                            + "if (prompt) {"
                            + "  var optOut = document.getElementById('privacy_pref_optout');"
                            + "  if (optOut) { optOut.click(); }"
                            + "  var submit = document.getElementById('consent_prompt_submit');"
                            + "  if (submit) { submit.click(); }"
                            + "  prompt.style.display = 'none';"
                            + "}"
                            + "var notice = document.getElementById('notice-container');"
                            + "if (notice) { notice.style.display = 'none'; }"
            );
        } catch (RuntimeException ignored) {
            // The page may still be navigating while overlays are dismissed.
        }
    }

    protected WebElement visible(By locator) {
        dismissSiteOverlays();
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void waitUntilDisplayed(By locator) {
        try {
            visible(locator);
        } catch (TimeoutException ignored) {
            // The assertion reports the missing element.
        }
    }

    protected WebElement clickable(By locator) {
        dismissSiteOverlays();
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    protected void click(By locator) {
        WebElement element = clickable(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (RuntimeException exception) {
            clickWithJs(element);
        }
    }

    protected void type(By locator, String value) {
        WebElement element = visible(locator);
        element.clear();
        if (value != null && !value.isEmpty()) {
            element.sendKeys(value);
        }
    }

    protected void hover(By locator) {
        WebElement element = visible(locator);
        new Actions(driver).moveToElement(element).perform();
    }

    protected void selectByVisibleText(By locator, String text) {
        new Select(visible(locator)).selectByVisibleText(text);
    }

    protected String textOf(By locator) {
        return visible(locator).getText().trim();
    }

    protected boolean isDisplayed(By locator) {
        dismissSiteOverlays();
        List<WebElement> elements = driver.findElements(locator);
        return !elements.isEmpty() && elements.get(0).isDisplayed();
    }

    protected WebElement firstDisplayed(By locator) {
        dismissSiteOverlays();
        wait.until(ExpectedConditions.presenceOfElementLocated(locator));
        for (WebElement element : driver.findElements(locator)) {
            if (element.isDisplayed()) {
                return element;
            }
        }
        throw new IllegalStateException("No displayed element found for: " + locator);
    }

    protected void clickFirstDisplayed(By locator) {
        WebElement element = firstDisplayed(locator);
        scrollIntoView(element);
        try {
            element.click();
        } catch (RuntimeException exception) {
            clickWithJs(element);
        }
    }

    protected void scrollIntoView(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                element
        );
    }

    protected void clickWithJs(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public String pageTitle() {
        return driver.getTitle();
    }
}
