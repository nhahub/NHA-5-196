package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ForgotLoginPage extends BasePage {
    private final By firstNameInput = By.id("firstName");
    private final By lastNameInput = By.id("lastName");
    private final By streetInput = By.id("address.street");
    private final By cityInput = By.id("address.city");
    private final By stateInput = By.id("address.state");
    private final By zipInput = By.id("address.zipCode");
    private final By ssnInput = By.id("ssn");
    private final By firstNameError = By.id("firstName.errors");
    private final By lastNameError = By.id("lastName.errors");
    private final By streetError = By.id("address.street.errors");
    private final By cityError = By.id("address.city.errors");
    private final By stateError = By.id("address.state.errors");
    private final By zipError = By.id("address.zipCode.errors");
    private final By ssnError = By.id("ssn.errors");

    public ForgotLoginPage(WebDriver driver) {
        super(driver);
    }

    public ForgotLoginPage open() {
        driver.get(BASE_URL + "lookup.htm");
        visible(firstNameInput);
        return this;
    }

    public void submit() {
        click(By.cssSelector("input[value='Find My Login Info']"));
    }

    public String text() {
        return panelText();
    }

    public void fillCustomer(String firstName, String lastName, String street, String city,
                             String state, String zip, String ssn) {
        fill(firstNameInput, firstName);
        fill(lastNameInput, lastName);
        fill(streetInput, street);
        fill(cityInput, city);
        fill(stateInput, state);
        fill(zipInput, zip);
        fill(ssnInput, ssn);
    }

    public String firstNameError() {
        return visible(firstNameError).getText();
    }

    public String lastNameError() {
        return visible(lastNameError).getText();
    }

    public String streetError() {
        return visible(streetError).getText();
    }

    public String cityError() {
        return visible(cityError).getText();
    }

    public String stateError() {
        return visible(stateError).getText();
    }

    public String zipError() {
        return visible(zipError).getText();
    }

    public String ssnError() {
        return visible(ssnError).getText();
    }
}
