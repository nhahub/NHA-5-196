package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class FindTransactionsPage extends BasePage {
    private final String username;
    private final String password;
    private final By accountSelect = By.id("accountId");

    public FindTransactionsPage(WebDriver driver, String username, String password) {
        super(driver);
        this.username = username;
        this.password = password;
    }

    public FindTransactionsPage open() {
        if (driver.findElements(By.linkText("Log Out")).isEmpty()) {
            driver.get(BASE_URL + "index.htm");
            fill(By.name("username"), username);
            fill(By.name("password"), password);
            click(By.cssSelector("input[value='Log In']"));
            wait.until(ExpectedConditions.textToBePresentInElementLocated(
                    By.id("leftPanel"), "Account Services"));
        }
        driver.get(BASE_URL + "findtrans.htm");
        visible(accountSelect);
        wait.until(d -> new Select(d.findElement(accountSelect)).getOptions().size() > 0);
        return this;
    }

    public void selectAccount(String accountId) {
        wait.until(d -> new Select(d.findElement(accountSelect)).getOptions().size() > 0);
        choose(accountSelect, accountId);
    }

    public void searchById(String id) {
        fill(By.id("transactionId"), id);
        submitAndWaitForResult(By.id("findById"));
    }

    public void searchByDate(String date) {
        fill(By.id("transactionDate"), date);
        submitAndWaitForResult(By.id("findByDate"));
    }

    public void searchByRange(String from, String to) {
        fill(By.id("fromDate"), from);
        fill(By.id("toDate"), to);
        submitAndWaitForResult(By.id("findByDateRange"));
    }

    public void searchByAmount(String amount) {
        fill(By.id("amount"), amount);
        submitAndWaitForResult(By.id("findByAmount"));
    }

    public String text() {
        return panelText();
    }

    public String resultsText() {
        return driver.findElements(By.id("transactionTable")).isEmpty()
                ? "" : driver.findElement(By.id("transactionTable")).getText();
    }

    public int resultCount() {
        return driver.findElements(By.cssSelector("#transactionTable tbody tr")).size();
    }
}
