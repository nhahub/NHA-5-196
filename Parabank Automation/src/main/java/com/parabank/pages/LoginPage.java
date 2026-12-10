package com.parabank.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import com.parabank.components.HeaderComponent;

public class LoginPage extends BasePage {
    private final By username = By.name("username");
    private final By password = By.name("password");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(BASE_URL + "index.htm");
        visible(username);
        return this;
    }

    public void login(String user, String pass) {
        fill(username, user);
        fill(password, pass);
        click(By.cssSelector("input[value='Log In']"));
    }

    public String errorText() {
        return panelText();
    }

    public RegisterPage openRegistration() {
        click(By.linkText("Register"));
        return new RegisterPage(driver);
    }

    public ForgotLoginPage openForgotLogin() {
        click(By.linkText("Forgot login info?"));
        return new ForgotLoginPage(driver);
    }

    public void logout() {
        new HeaderComponent(driver).logout();
    }

    public boolean isLoginFormVisible() {
        return !driver.findElements(username).isEmpty();
    }
}
