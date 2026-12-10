package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class RequestLoanPage extends BasePage {
    public RequestLoanPage(WebDriver driver) {
        super(driver);
    }

    public RequestLoanPage open() {
        driver.get(BASE_URL + "requestloan.htm");
        visible(By.id("amount"));
        wait.until(d -> new Select(d.findElement(By.id("fromAccountId"))).getOptions().size() > 0);
        return this;
    }

    public void submit(String amount, String downPayment, String account) {
        fill(By.id("amount"), amount);
        fill(By.id("downPayment"), downPayment);
        choose(By.id("fromAccountId"), account);
        submitAndWaitForResult(By.cssSelector("input[value='Apply Now']"));
    }

    public String text() {
        return panelText();
    }
}
