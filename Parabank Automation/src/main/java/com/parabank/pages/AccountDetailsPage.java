package com.parabank.pages;

import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class AccountDetailsPage extends BasePage {
    public AccountDetailsPage(WebDriver driver) {
        super(driver);
    }

    public AccountDetailsPage open(String accountId) {
        driver.get(BASE_URL + "activity.htm?id=" + accountId);
        visible(By.id("accountType"));
        return this;
    }

    public String accountId() {
        By accountId = By.id("accountId");
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions
                .textMatches(accountId, Pattern.compile("\\d+")));
        return visible(accountId).getText();
    }

    public String accountType() {
        return visible(By.id("accountType")).getText();
    }

    public String balance() {
        return visible(By.id("balance")).getText();
    }

    public String availableBalance() {
        return visible(By.id("availableBalance")).getText();
    }

    public void filterActivity(String month, String type) {
        choose(By.id("month"), month);
        choose(By.id("transactionType"), type);
        click(By.cssSelector("input[value='Go']"));
        visible(By.id("transactionTable"));
    }

    public List<String> transactionTypes() {
        return driver.findElements(By.cssSelector("#transactionTable tbody tr td:nth-child(2)"))
                .stream().map(WebElement::getText).collect(Collectors.toList());
    }

    public String transactionTableText() {
        return visible(By.id("transactionTable")).getText();
    }

    public String firstTransactionDate() {
        return driver.findElement(By.cssSelector("#transactionTable tbody tr:first-child td:first-child")).getText();
    }
}
