package com.parabank.components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class HeaderComponent {
    private final WebDriverWait wait;

    public HeaderComponent(WebDriver driver) {
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void openProducts() {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Products"))).click();
    }

    public void logout() {
        wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Log Out"))).click();
    }

}
