package com.parabank.pages;

import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class ParasoftProductsPage extends BasePage {
    private final By productCards = By.cssSelector("[data-tab-content] .tab-card-item");
    private final By categoryControls = By.cssSelector("[data-tab-cards-tabs] button[data-tab]");

    public ParasoftProductsPage(WebDriver driver) {
        super(driver);
    }

    public ParasoftProductsPage open() {
        driver.get("https://www.parasoft.com/products/");
        // The page no longer wraps content in <main>; wait on the heading and the tab bar instead.
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.tagName("h1")));
        visible(By.cssSelector("[data-tab-cards-tabs]"));
        wait.until(d -> !d.findElements(productCards).isEmpty());
        return this;
    }

    public List<WebElement> categoryTabs() {
        return driver.findElements(categoryControls);
    }

    public void selectCategoryTab(int index) {
        List<WebElement> tabs = driver.findElements(categoryControls);
        if (index < 0 || index >= tabs.size()) {
            throw new IndexOutOfBoundsException("Product category index is unavailable");
        }
        String tabIndex = tabs.get(index).getAttribute("data-tab");
        wait.until(ExpectedConditions.elementToBeClickable(tabs.get(index))).click();
        wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("[data-tab-content='" + tabIndex + "']")));
        wait.until(d -> d.findElements(By.cssSelector(
                "[data-tab-content='" + tabIndex + "'] .tab-card-item"))
                .stream().anyMatch(WebElement::isDisplayed));
    }

    public boolean hasProductCards() {
        return wait.until(d -> d.findElements(productCards).stream().anyMatch(WebElement::isDisplayed));
    }

    public int productCardCount() {
        wait.until(d -> d.findElements(productCards).stream().anyMatch(WebElement::isDisplayed));
        return (int) driver.findElements(productCards).stream().filter(WebElement::isDisplayed).count();
    }

    public List<String> activeTabLabels() {
        return categoryTabs().stream()
                .filter(tab -> tab.getAttribute("class") != null
                        && tab.getAttribute("class").contains("bg-blue50"))
                .map(WebElement::getText).collect(Collectors.toList());
    }
}
