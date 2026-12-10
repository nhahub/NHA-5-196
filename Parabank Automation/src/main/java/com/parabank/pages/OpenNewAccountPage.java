package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

public class OpenNewAccountPage extends BasePage {
    public OpenNewAccountPage(WebDriver driver) {
        super(driver);
    }

    public OpenNewAccountPage open() {
        driver.get(BASE_URL + "openaccount.htm");
        visible(By.id("type"));
        wait.until(d -> new Select(d.findElement(By.id("fromAccountId"))).getOptions().size() > 0);
        return this;
    }

    public void openAccount(String type, String fundingAccount) {
        choose(By.id("type"), type);
        choose(By.id("fromAccountId"), fundingAccount);
        submitAndWaitForResult(By.cssSelector("input[value='Open New Account']"));
    }

    public String confirmationText() {
        return panelText();
    }

    public String newAccountId() {
        return visible(By.id("newAccountId")).getText();
    }

    public int fundingAccountCount() {
        return new Select(visible(By.id("fromAccountId"))).getOptions().size();
    }

    public boolean hasCustomDepositField() {
        return !driver.findElements(By.id("amount")).isEmpty();
    }
}
