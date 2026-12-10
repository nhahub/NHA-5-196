package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;

public class RegisterPage extends BasePage {
    public enum RegistrationResult {
        REGISTERED,
        TRANSIENT_SERVER_ERROR
    }

    private final By firstNameInput = By.id("customer.firstName");
    private final By lastNameInput = By.id("customer.lastName");
    private final By streetInput = By.id("customer.address.street");
    private final By cityInput = By.id("customer.address.city");
    private final By stateInput = By.id("customer.address.state");
    private final By zipInput = By.id("customer.address.zipCode");
    private final By phoneInput = By.id("customer.phoneNumber");
    private final By ssnInput = By.id("customer.ssn");
    private final By usernameInput = By.id("customer.username");
    private final By passwordInput = By.id("customer.password");
    private final By repeatedPasswordInput = By.id("repeatedPassword");
    private final By firstNameError = By.id("customer.firstName.errors");
    private final By lastNameError = By.id("customer.lastName.errors");
    private final By streetError = By.id("customer.address.street.errors");
    private final By cityError = By.id("customer.address.city.errors");
    private final By stateError = By.id("customer.address.state.errors");
    private final By zipError = By.id("customer.address.zipCode.errors");
    private final By ssnError = By.id("customer.ssn.errors");
    private final By usernameError = By.id("customer.username.errors");
    private final By passwordError = By.id("customer.password.errors");
    private final By repeatedPasswordError = By.id("repeatedPassword.errors");

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        driver.get(BASE_URL + "register.htm");
        visible(firstNameInput);
        return this;
    }

    public void fillRegistrationForm(String firstName, String lastName, String street, String city,
                                     String state, String zip, String phone, String ssn,
                                     String username, String password, String repeatedPassword) {
        fill(firstNameInput, firstName);
        fill(lastNameInput, lastName);
        fill(streetInput, street);
        fill(cityInput, city);
        fill(stateInput, state);
        fill(zipInput, zip);
        fill(phoneInput, phone);
        fill(ssnInput, ssn);
        fill(usernameInput, username);
        fill(passwordInput, password);
        fill(repeatedPasswordInput, repeatedPassword);
    }

    public void submit() {
        click(By.cssSelector("input[value='Register']"));
    }

    public RegistrationResult submitAndWaitForResult() {
        submit();
        // Wait until the page shows either the welcome message or ParaBank's internal error.
        return wait.ignoring(StaleElementReferenceException.class).until(d -> {
            String pageText = d.findElement(By.tagName("body")).getText().toLowerCase();
            if (pageText.contains("your account was created successfully")) {
                return RegistrationResult.REGISTERED;
            }
            if (pageText.contains("an internal error has occurred")) {
                return RegistrationResult.TRANSIENT_SERVER_ERROR;
            }
            return null;
        });
    }

    public String text() {
        return panelText();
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

    public String usernameError() {
        return visible(usernameError).getText();
    }

    public String passwordError() {
        return visible(passwordError).getText();
    }

    public String repeatedPasswordError() {
        return visible(repeatedPasswordError).getText();
    }
}
