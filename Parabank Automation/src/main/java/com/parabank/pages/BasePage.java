package com.parabank.pages;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public abstract class BasePage {
    public static final String BASE_URL = "https://parabank.parasoft.com/parabank/";
    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected WebElement visible(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    protected void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    protected void fill(By locator, String value) {
        WebElement element = visible(locator);
        element.clear();
        element.sendKeys(value);
    }

    protected String panelText() {
        return visible(By.id("rightPanel")).getText();
    }

    // Click submit, then wait until the page shows the result (the panel text changes).
    protected void submitAndWaitForResult(By submitButton) {
        String before = panelText();
        click(submitButton);
        wait.ignoring(StaleElementReferenceException.class)
                .until(d -> !d.findElement(By.id("rightPanel")).getText().equals(before));
    }

    protected void choose(By locator, String value) {
        new Select(visible(locator)).selectByVisibleText(value);
    }
}
