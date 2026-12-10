package com.parabank.tests;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.LoginPage;
import com.parabank.pages.RequestLoanPage;
import com.parabank.pages.UpdateContactInfoPage;

public class LoanAndProfileTest extends BaseTest {
    @Test(description = "AUTO_42 | TC_113 | Req_027")
    public void testValidLoanRequestApproved() {
        String account = firstAccount();
        RequestLoanPage page = new RequestLoanPage(driver).open();
        page.submit("100", "50", account);
        Assert.assertTrue(page.text().toLowerCase().contains("approved"),
                "Loan result should display Approved for a valid request with a sufficient down payment");
    }

    @Test(description = "AUTO_43 | TC_129 | Req_029")
    public void testLoanDownPaymentExceedingBalance() {
        String account = firstAccount();
        double balance = currencyValue(new AccountsOverviewPage(driver).open().balanceFor(account));
        RequestLoanPage page = new RequestLoanPage(driver).open();
        page.submit(String.format(java.util.Locale.US, "%.2f", balance + 100.0),
                String.format(java.util.Locale.US, "%.2f", balance + 0.01), account);
        Assert.assertTrue(page.text().toLowerCase().contains("denied"), "Loan with down payment above available balance should be denied");
        Assert.assertTrue(page.text().toLowerCase().contains("insufficient") || page.text().toLowerCase().contains("fund"),
                "Denial should explain insufficient available funds");
    }

    @Test(description = "AUTO_44 | TC_115 | Req_028")
    public void testLoanRequestEmptyAmount() {
        String account = firstAccount();
        RequestLoanPage page = new RequestLoanPage(driver).open();
        page.submit("", "", account);
        Assert.assertFalse(page.text().toLowerCase().contains("approved"), "Loan request without an amount should not be approved");
        Assert.assertTrue(page.text().toLowerCase().contains("error") || page.text().toLowerCase().contains("required")
                        || page.text().toLowerCase().contains("valid"),
                "Empty loan amount should show a validation error");
    }

    @Test(description = "AUTO_45 | TC_100 | Req_025")
    public void testValidUpdateContactInfo() {
        registerCustomer();
        UpdateContactInfoPage page = new UpdateContactInfoPage(driver).open();
        page.fillContactInfo("Updated", "Customer", "20 Test Avenue", "Cairo", "Cairo", "11511", "01012345678");
        page.submit();
        Assert.assertTrue(page.text().contains("Profile Updated"), "Valid profile update should confirm the saved changes");
    }

    @Test(description = "AUTO_46 | TC_111 | Req_026")
    public void testUpdatedContactPersistsAfterRelogin() {
        registerCustomer();
        UpdateContactInfoPage page = new UpdateContactInfoPage(driver).open();
        page.enterCity("Persistent City");
        page.submit();
        Assert.assertTrue(page.text().contains("Profile Updated"), "City update should be accepted before relogin");
        new LoginPage(driver).logout();
        new LoginPage(driver).open().login(username, password);
        wait.until(d -> d.findElement(By.id("leftPanel")).getText().contains("Account Services"));
        Assert.assertEquals(new UpdateContactInfoPage(driver).open().city(), "Persistent City",
                "Updated city should persist after logout and login");
    }

    @Test(description = "AUTO_60 | TC_101 | Req_025")
    public void testUpdateContactEmptyFirstName() {
        registerCustomer();
        UpdateContactInfoPage page = new UpdateContactInfoPage(driver).open();
        page.enterFirstName("");
        page.submit();
        Assert.assertTrue(page.firstNameError().contains("First name is required"),
                "Empty first name should show its required-field validation");
        Assert.assertFalse(page.text().contains("Profile Updated"), "Profile should not be updated when first name is empty");
    }
}
