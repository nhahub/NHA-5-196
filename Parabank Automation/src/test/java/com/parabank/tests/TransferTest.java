package com.parabank.tests;

import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.TransferFundsPage;

public class TransferTest extends BaseTest {
    @Test(description = "AUTO_21 | TC_022 | Req_009")
    public void testValidFundTransfer() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("10.00", accounts.get(0), accounts.get(1));
        String text = page.text();
        Assert.assertTrue(text.contains("Transfer Complete!"), "Valid transfer should complete");
        Assert.assertTrue(text.contains("10.00"), "Transfer confirmation should show the amount");
        Assert.assertTrue(text.contains(accounts.get(0)) && text.contains(accounts.get(1)),
                "Transfer confirmation should show both accounts");
    }

    @Test(description = "AUTO_22 | TC_025 | Req_010")
    public void testTransferMinBoundaryAmount() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("0.01", accounts.get(0), accounts.get(1));
        Assert.assertTrue(page.text().contains("Transfer Complete!"), "A transfer of the minimum positive amount should complete");
    }

    @Test(description = "AUTO_23 | TC_024 | Req_010")
    public void testTransferZeroAmount() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("0.00", accounts.get(0), accounts.get(1));
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Zero-value transfer should be rejected");
    }

    @Test(description = "AUTO_24 | TC_028 | Req_010")
    public void testTransferNegativeAmount() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("-50", accounts.get(0), accounts.get(1));
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Negative transfer amount should not complete");
    }

    @Test(description = "AUTO_25 | TC_027 | Req_010")
    public void testTransferEmptyAmount() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("", accounts.get(0), accounts.get(1));
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Transfer with an empty amount should not complete");
    }

    @Test(description = "AUTO_26 | TC_029 | Req_010")
    public void testTransferNonNumericAmount() {
        List<String> accounts = ensureAccounts(2);
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("abc", accounts.get(0), accounts.get(1));
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Non-numeric transfer amount should not complete");
    }

    @Test(description = "AUTO_27 | TC_035 | Req_011")
    public void testTransferExceedingBalance() {
        List<String> accounts = ensureAccounts(2);
        AccountsOverviewPage overview = new AccountsOverviewPage(driver).open();
        double balance = currencyValue(overview.balanceFor(accounts.get(0)));
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer(String.format(java.util.Locale.US, "%.2f", balance + 0.01), accounts.get(0), accounts.get(1));
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Transfer above available funds should be rejected");
        Assert.assertTrue(page.text().toLowerCase().contains("insufficient") || page.text().toLowerCase().contains("error"),
                "Insufficient-funds rejection should be explained");
    }

    @Test(description = "AUTO_28 | TC_038 | Req_013")
    public void testBalancesUpdatedAfterTransfer() {
        List<String> accounts = ensureAccounts(2);
        AccountsOverviewPage before = new AccountsOverviewPage(driver).open();
        double sourceBefore = currencyValue(before.balanceFor(accounts.get(0)));
        double destinationBefore = currencyValue(before.balanceFor(accounts.get(1)));
        new TransferFundsPage(driver).open().transfer("7.50", accounts.get(0), accounts.get(1));
        AccountsOverviewPage after = new AccountsOverviewPage(driver).open();
        Assert.assertEquals(currencyValue(after.balanceFor(accounts.get(0))), sourceBefore - 7.50, 0.001,
                "Source account balance should decrease by the transfer amount");
        Assert.assertEquals(currencyValue(after.balanceFor(accounts.get(1))), destinationBefore + 7.50, 0.001,
                "Destination account balance should increase by the transfer amount");
    }

    @Test(description = "AUTO_57 | TC_037 | Req_012")
    public void testTransferSameFromAndToAccount() {
        String account = firstAccount();
        TransferFundsPage page = new TransferFundsPage(driver).open();
        page.transfer("5.00", account, account);
        Assert.assertFalse(page.text().contains("Transfer Complete!"), "Transfer to the same account should be rejected");
    }
}
