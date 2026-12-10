package com.parabank.tests;

import java.time.Duration;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import com.parabank.pages.BasePage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.OpenNewAccountPage;
import com.parabank.pages.RegisterPage;

public abstract class BaseTest {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected String username;
    protected final String password = "AutoPass1";
    protected final String firstName = "Auto";
    protected final String lastName = "Tester";
    protected final String street = "5 Nile St";
    protected final String city = "Alexandria";
    protected final String state = "Alexandria";
    protected final String zip = "21500";
    protected final String phone = "0123456789";
    protected String ssn;

    @BeforeMethod
    public void startBrowser() {
        driver = new ChromeDriver();
        driver.manage().window().maximize();
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        generateCustomerIdentity();
    }

    @AfterMethod(alwaysRun = true)
    public void stopBrowser() {
        if (driver != null) {
            driver.quit();
        }
    }

    // ParaBank sometimes returns an internal error on register, so try twice with a new username.
    protected void registerFreshCustomer() {
        for (int attempt = 0; attempt < 2; attempt++) {
            RegisterPage register = new RegisterPage(driver).open();
            register.fillRegistrationForm(firstName, lastName, street, city, state, zip, phone, ssn,
                    username, password, password);
            if (register.submitAndWaitForResult() == RegisterPage.RegistrationResult.REGISTERED) {
                return;
            }
            generateCustomerIdentity();
        }
        Assert.fail("Customer registration did not complete");
    }

    protected void registerCustomer() {
        registerFreshCustomer();
    }

    protected void registerAndLogout() {
        registerFreshCustomer();
        new LoginPage(driver).logout();
        wait.until(d -> !d.findElements(By.name("username")).isEmpty());
    }

    protected void loginCustomer() {
        new LoginPage(driver).open().login(username, password);
        wait.until(d -> d.findElement(By.id("leftPanel")).getText().contains("Account Services"));
    }

    protected List<String> ensureAccounts(int count) {
        Assert.assertTrue(count > 0, "At least one account is required");
        if (driver.findElements(By.linkText("Log Out")).isEmpty()) {
            registerFreshCustomer();
        }
        List<String> ids = navigateToOverviewAndReadAccounts();
        Assert.assertFalse(ids.isEmpty(), "Accounts Overview should show a funding account");
        while (ids.size() < count) {
            new OpenNewAccountPage(driver).open().openAccount("CHECKING", ids.get(0));
            wait.until(d -> !d.findElements(By.id("newAccountId")).isEmpty());
            ids = navigateToOverviewAndReadAccounts();
        }
        Assert.assertTrue(ids.size() >= count, "Customer should have enough accounts for the scenario");
        return ids;
    }

    private List<String> navigateToOverviewAndReadAccounts() {
        driver.get(BasePage.BASE_URL + "overview.htm");
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("#accountTable tbody tr")));
        return driver.findElements(By.cssSelector("#accountTable tbody tr td:first-child a"))
                .stream().map(WebElement::getText).toList();
    }

    private void generateCustomerIdentity() {
        // Unique username from a UUID. ParaBank allows max 20 characters (longer ones show
        // "This username already exists."), so we use "abdo_" + 12 characters = 17.
        username = "abdo_" + UUID.randomUUID().toString().replace("-", "").substring(0, 12);
        ssn = String.valueOf(ThreadLocalRandom.current().nextInt(100000000, 999999999));
    }

    protected String firstAccount() {
        return ensureAccounts(1).get(0);
    }

    protected double currencyValue(String value) {
        return Double.parseDouble(value.replace("$", "").replace(",", "").trim());
    }

    protected String firstTransactionId(String accountId) {
        driver.get(BasePage.BASE_URL + "activity.htm?id=" + accountId);
        wait.until(d -> !d.findElements(By.id("transactionTable")).isEmpty());
        List<WebElement> links = driver.findElements(By.cssSelector("#transactionTable a"));
        Assert.assertFalse(links.isEmpty(), "A transaction link should exist for the prepared account");
        String href = links.get(0).getAttribute("href");
        return href.substring(href.lastIndexOf('=') + 1);
    }
}
