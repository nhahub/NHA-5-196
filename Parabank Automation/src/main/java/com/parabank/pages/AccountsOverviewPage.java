package com.parabank.pages;

import java.util.List;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AccountsOverviewPage extends BasePage {
    private final By accountTable = By.id("accountTable");

    public AccountsOverviewPage(WebDriver driver) {
        super(driver);
    }

    public AccountsOverviewPage open() {
        driver.get(BASE_URL + "overview.htm");
        visible(accountTable);
        return this;
    }

    public List<String> accountNumbers() {
        return driver.findElements(By.cssSelector("#accountTable tbody tr td a"))
                .stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public String tableText() {
        return visible(accountTable).getText();
    }

    public String totalText() {
        List<WebElement> cells = driver.findElements(By.cssSelector("#accountTable tbody tr:last-child td"));
        return cells.size() < 2 ? "" : cells.get(1).getText();
    }

    public AccountDetailsPage openAccount(String account) {
        click(By.linkText(account));
        visible(By.id("accountType"));
        return new AccountDetailsPage(driver);
    }

    public String balanceFor(String account) {
        return driver.findElement(By.xpath("//table[@id='accountTable']//a[normalize-space()='" + account
                + "']/ancestor::tr/td[2]")).getText();
    }

    public String totalAmount() {
        return totalText().replace("$", "").replace(",", "").trim();
    }

    public List<Double> accountBalances() {
        return driver.findElements(By.cssSelector("#accountTable tbody tr"))
                .stream()
                .filter(row -> !row.findElements(By.cssSelector("td a")).isEmpty())
                .map(row -> Double.parseDouble(row.findElements(By.tagName("td")).get(1)
                        .getText().replace("$", "").replace(",", "").trim()))
                .toList();
    }
}
