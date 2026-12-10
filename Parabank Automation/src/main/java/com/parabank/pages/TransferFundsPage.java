package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class TransferFundsPage extends BasePage {
    public TransferFundsPage(WebDriver driver) {
        super(driver);
    }

    public TransferFundsPage open() {
        driver.get(BASE_URL + "transfer.htm");
        visible(By.id("amount"));
        wait.until(d -> new Select(d.findElement(By.id("fromAccountId"))).getOptions().size() > 0);
        return this;
    }

    public void transfer(String amount, String from, String to) {
        fill(By.id("amount"), amount);
        if (from != null) choose(By.id("fromAccountId"), from);
        if (to != null) choose(By.id("toAccountId"), to);
        submitAndWaitForResult(By.cssSelector("input[value='Transfer']"));
    }

    public String text() {
        return panelText();
    }

    public int accountOptionCount() {
        return new Select(visible(By.id("fromAccountId"))).getOptions().size();
    }
}
