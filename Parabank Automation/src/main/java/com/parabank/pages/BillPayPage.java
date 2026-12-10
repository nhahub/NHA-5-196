package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class BillPayPage extends BasePage {
    private final By payeeNameInput = By.name("payee.name");
    private final By streetInput = By.name("payee.address.street");
    private final By cityInput = By.name("payee.address.city");
    private final By stateInput = By.name("payee.address.state");
    private final By zipInput = By.name("payee.address.zipCode");
    private final By phoneInput = By.name("payee.phoneNumber");
    private final By payeeAccountInput = By.name("payee.accountNumber");
    private final By verifyAccountInput = By.name("verifyAccount");
    private final By amountInput = By.name("amount");
    private final By fundingAccountSelect = By.name("fromAccountId");
    private final By payeeNameError = By.id("validationModel-name");
    private final By payeeAccountEmptyError = By.id("validationModel-account-empty");
    private final By payeeAccountInvalidError = By.id("validationModel-account-invalid");
    private final By amountEmptyError = By.id("validationModel-amount-empty");
    private final By amountInvalidError = By.id("validationModel-amount-invalid");

    public BillPayPage(WebDriver driver) {
        super(driver);
    }

    public BillPayPage open() {
        driver.get(BASE_URL + "billpay.htm");
        visible(payeeNameInput);
        wait.until(d -> new Select(d.findElement(fundingAccountSelect)).getOptions().size() > 0);
        return this;
    }

    public void fillPaymentForm(String name, String street, String city, String state, String zip,
                               String phone, String account, String verifyAccount, String amount) {
        fill(payeeNameInput, name);
        fill(streetInput, street);
        fill(cityInput, city);
        fill(stateInput, state);
        fill(zipInput, zip);
        fill(phoneInput, phone);
        fill(payeeAccountInput, account);
        fill(verifyAccountInput, verifyAccount);
        fill(amountInput, amount);
    }

    public void submit(String accountId) {
        choose(fundingAccountSelect, accountId);
        submitAndWaitForResult(By.cssSelector("input[value='Send Payment']"));
    }

    public String text() {
        return panelText();
    }

    public String payeeNameError() {
        return visible(payeeNameError).getText();
    }

    // Hidden elements return "" from getText(), so this returns whichever error is shown.
    public String payeeAccountError() {
        return driver.findElement(payeeAccountEmptyError).getText()
                + driver.findElement(payeeAccountInvalidError).getText();
    }

    public String amountError() {
        return driver.findElement(amountEmptyError).getText()
                + driver.findElement(amountInvalidError).getText();
    }

    public int accountOptionCount() {
        return new Select(visible(fundingAccountSelect)).getOptions().size();
    }
}
