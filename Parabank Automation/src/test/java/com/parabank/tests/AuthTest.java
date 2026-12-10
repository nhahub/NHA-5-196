package com.parabank.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.ForgotLoginPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.RegisterPage;

public class AuthTest extends BaseTest {
    @Test(description = "AUTO_01 | TC_145 | Req_042")
    public void testValidRegistration() {
        // registerFreshCustomer() fails the test unless registration completes (with one retry on
        // ParaBank's transient internal error).
        registerFreshCustomer();
        Assert.assertFalse(new LoginPage(driver).isLoginFormVisible(), "Successful registration should leave the customer logged in");
    }

    @Test(description = "AUTO_02 | TC_146 | Req_037")
    public void testEmptyRegistrationForm() {
        RegisterPage page = new RegisterPage(driver).open();
        page.submit();
        Assert.assertTrue(page.firstNameError().contains("required"), "First name should be required");
        Assert.assertTrue(page.lastNameError().contains("required"), "Last name should be required");
        Assert.assertTrue(page.streetError().contains("required"), "Street should be required");
        Assert.assertTrue(page.cityError().contains("required"), "City should be required");
        Assert.assertTrue(page.stateError().contains("required"), "State should be required");
        Assert.assertTrue(page.zipError().contains("required"), "ZIP code should be required");
        Assert.assertTrue(page.ssnError().contains("required"), "SSN should be required");
        Assert.assertTrue(page.usernameError().contains("required"), "Username should be required");
        Assert.assertTrue(page.passwordError().contains("required"), "Password should be required");
    }

    @Test(description = "AUTO_03 | TC_147 | Req_037")
    public void testRegisterEmptyUsername() {
        RegisterPage page = new RegisterPage(driver).open();
        page.fillRegistrationForm(firstName, lastName, street, city, state, zip, phone, ssn,
                "", password, password);
        page.submit();
        Assert.assertTrue(page.usernameError().contains("Username is required."), "Empty username should show its required-field validation");
    }

    @Test(description = "AUTO_04 | TC_148 | Req_040")
    public void testRegisterMismatchedPasswords() {
        RegisterPage page = new RegisterPage(driver).open();
        page.fillRegistrationForm(firstName, lastName, street, city, state, zip, phone, ssn,
                username, password, password + "Different");
        page.submit();
        Assert.assertTrue(page.repeatedPasswordError().contains("Passwords did not match."), "Mismatched passwords should be rejected");
    }

    @Test(description = "AUTO_05 | TC_150 | Req_037")
    public void testRegisterEmptySSN() {
        RegisterPage page = new RegisterPage(driver).open();
        page.fillRegistrationForm(firstName, lastName, street, city, state, zip, phone, "",
                username, password, password);
        page.submit();
        Assert.assertTrue(page.ssnError().contains("Social Security Number is required."), "Empty SSN should show its required-field validation");
    }

    @Test(description = "AUTO_07 | TC_184 | Req_050")
    public void testValidLogin() {
        registerAndLogout();
        LoginPage page = new LoginPage(driver).open();
        page.login(username, password);
        String text = wait.until(d -> d.findElement(By.id("leftPanel")).getText());
        Assert.assertTrue(text.contains("Account Services"), "Valid login should open the authenticated accounts area");
    }

    @Test(description = "AUTO_08 | TC_271 | Req_090")
    public void testLoginWrongPassword() {
        registerAndLogout();
        LoginPage page = new LoginPage(driver).open();
        page.login(username, password + "wrong");
        String text = wait.until(d -> d.findElement(By.id("rightPanel")).getText());
        Assert.assertTrue(text.toLowerCase().contains("could not be verified"), "Wrong password should be rejected with the verification error");
    }

    @Test(description = "AUTO_09 | TC_273 | Req_090")
    public void testLoginNonExistentUser() {
        LoginPage page = new LoginPage(driver).open();
        page.login(username, password);
        String text = wait.until(d -> d.findElement(By.id("rightPanel")).getText());
        Assert.assertTrue(text.toLowerCase().contains("error"), "Unknown username should be rejected with an error");
    }

    @Test(description = "AUTO_10 | TC_187 | Req_053")
    public void testLoginEmptyFields() {
        LoginPage page = new LoginPage(driver).open();
        page.login("", "");
        Assert.assertTrue(page.errorText().contains("Please enter a username and password."), "Empty credentials should show the required login error");
    }

    @Test(description = "AUTO_12 | TC_135 | Req_031")
    public void testSuccessfulLogout() {
        registerCustomer();
        new LoginPage(driver).logout();
        Assert.assertTrue(wait.until(d -> !d.findElements(By.name("username")).isEmpty()), "Logout should return to the login form");
    }

    @Test(description = "AUTO_13 | TC_137 | Req_031")
    public void testDirectUrlAfterLogout() {
        registerCustomer();
        new LoginPage(driver).logout();
        driver.get("https://parabank.parasoft.com/parabank/overview.htm");
        Assert.assertTrue(wait.until(d -> !d.findElements(By.name("username")).isEmpty()
                || d.getCurrentUrl().contains("index.htm")), "Overview URL should redirect to login after logout");
    }

    @Test(description = "AUTO_51 | TC_214 | Req_071")
    public void testRecoverLoginValidDetails() {
        registerFreshCustomer();
        String registeredFirstName = firstName;
        String registeredLastName = lastName;
        String registeredStreet = street;
        String registeredCity = city;
        String registeredState = state;
        String registeredZip = zip;
        String registeredSsn = ssn;
        new LoginPage(driver).logout();
        wait.until(d -> !d.findElements(By.name("username")).isEmpty());
        ForgotLoginPage page = new ForgotLoginPage(driver).open();
        page.fillCustomer(registeredFirstName, registeredLastName, registeredStreet, registeredCity,
                registeredState, registeredZip, registeredSsn);
        page.submit();
        String result = wait.until(d -> d.findElement(By.id("rightPanel")).getText());
        Assert.assertTrue(result.contains(username), "Customer lookup should return the registered username");
        Assert.assertTrue(result.toLowerCase().contains("password"), "Customer lookup result should display password recovery information");
    }

    @Test(description = "AUTO_52 | TC_215 | Req_073")
    public void testRecoverLoginWrongSSN() {
        registerAndLogout();
        ForgotLoginPage page = new ForgotLoginPage(driver).open();
        page.fillCustomer(firstName, lastName, street, city, state, zip, "000000000");
        page.submit();
        Assert.assertTrue(page.text().contains("The customer information provided could not be found."), "Wrong SSN should not match a customer");
    }

    @Test(description = "AUTO_53 | TC_216 | Req_070")
    public void testRecoverLoginEmptyForm() {
        ForgotLoginPage page = new ForgotLoginPage(driver).open();
        page.submit();
        Assert.assertTrue(page.firstNameError().contains("required"), "First name lookup field should be required");
        Assert.assertTrue(page.lastNameError().contains("required"), "Last name lookup field should be required");
        Assert.assertTrue(page.streetError().contains("required"), "Street lookup field should be required");
        Assert.assertTrue(page.cityError().contains("required"), "City lookup field should be required");
        Assert.assertTrue(page.stateError().contains("required"), "State lookup field should be required");
        Assert.assertTrue(page.zipError().contains("required"), "ZIP lookup field should be required");
        Assert.assertTrue(page.ssnError().contains("required"), "SSN lookup field should be required");
    }

    @Test(description = "AUTO_54 | TC_218 | Req_074")
    public void testRecoverLoginUnregisteredUser() {
        ForgotLoginPage page = new ForgotLoginPage(driver).open();
        page.fillCustomer("Nobody", "Unregistered", "0 Nowhere Lane", "Ghost City", "GS", "00000", "000000000");
        page.submit();
        Assert.assertTrue(page.text().contains("The customer information provided could not be found."), "Unregistered customer should not match");
    }
}
