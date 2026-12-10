package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UpdateContactInfoPage extends BasePage {
    private final By firstNameInput = By.id("customer.firstName");
    private final By lastNameInput = By.id("customer.lastName");
    private final By streetInput = By.id("customer.address.street");
    private final By cityInput = By.id("customer.address.city");
    private final By stateInput = By.id("customer.address.state");
    private final By zipInput = By.id("customer.address.zipCode");
    private final By phoneInput = By.id("customer.phoneNumber");
    private final By firstNameError = By.id("firstName-error");

    public UpdateContactInfoPage(WebDriver driver) {
        super(driver);
    }

    public UpdateContactInfoPage open() {
        driver.get(BASE_URL + "updateprofile.htm");
        visible(firstNameInput);
        wait.until(d -> !d.findElement(firstNameInput).getAttribute("value").isBlank());
        return this;
    }

    public void fillContactInfo(String firstName, String lastName, String street, String city,
                                String state, String zip, String phone) {
        fill(firstNameInput, firstName);
        fill(lastNameInput, lastName);
        fill(streetInput, street);
        fill(cityInput, city);
        fill(stateInput, state);
        fill(zipInput, zip);
        fill(phoneInput, phone);
    }

    public void enterFirstName(String firstName) {
        fill(firstNameInput, firstName);
    }

    public void enterCity(String city) {
        fill(cityInput, city);
    }

    public String firstName() {
        return visible(firstNameInput).getAttribute("value");
    }

    public String city() {
        return visible(cityInput).getAttribute("value");
    }

    public void submit() {
        submitAndWaitForResult(By.cssSelector("input[value='Update Profile']"));
    }

    public String text() {
        return panelText();
    }

    public String firstNameError() {
        return visible(firstNameError).getText();
    }
}
