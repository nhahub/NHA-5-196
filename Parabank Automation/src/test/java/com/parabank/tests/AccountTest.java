package com.parabank.tests;

import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.OpenNewAccountPage;
import com.parabank.pages.TransferFundsPage;

public class AccountTest extends BaseTest {
    @Test(description = "AUTO_14 | TC_001 | Req_001")
    public void testOpenCheckingAccount() {
        String funding = firstAccount();
        OpenNewAccountPage page = new OpenNewAccountPage(driver).open();
        page.openAccount("CHECKING", funding);
        Assert.assertTrue(page.confirmationText().contains("Account Opened!"), "Checking account should open with a confirmation");
        Assert.assertFalse(page.newAccountId().isBlank(), "New checking account number should be displayed");
    }

    @Test(description = "AUTO_15 | TC_002 | Req_001")
    public void testOpenSavingsAccount() {
        String funding = firstAccount();
        OpenNewAccountPage page = new OpenNewAccountPage(driver).open();
        page.openAccount("SAVINGS", funding);
        Assert.assertTrue(page.confirmationText().contains("Account Opened!"), "Savings account should open with a confirmation");
        Assert.assertFalse(page.newAccountId().isBlank(), "New savings account number should be displayed");
    }

    @Test(description = "AUTO_16 | TC_005 | Req_003")
    public void testOpenAccountBelowMinDeposit() {
        List<String> ids = ensureAccounts(2);
        new TransferFundsPage(driver).open().transfer("0.01", ids.get(1), ids.get(0));
        OpenNewAccountPage page = new OpenNewAccountPage(driver).open();
        page.openAccount("CHECKING", ids.get(1));
        Assert.assertFalse(page.confirmationText().contains("Account Opened!"),
                "Account creation should be rejected when funding balance is below the $100 minimum");
    }

    @Test(description = "AUTO_17 | TC_008 | Req_004")
    public void testNewAccountInOverview() {
        String funding = firstAccount();
        double before = currencyValue(new AccountsOverviewPage(driver).open().balanceFor(funding));
        OpenNewAccountPage page = new OpenNewAccountPage(driver).open();
        page.openAccount("SAVINGS", funding);
        String created = page.newAccountId();
        AccountsOverviewPage overview = new AccountsOverviewPage(driver).open();
        Assert.assertTrue(overview.accountNumbers().contains(created), "Newly opened account should appear in the overview");
        Assert.assertEquals(currencyValue(overview.balanceFor(created)), 100.0, 0.001, "New account should receive its initial $100 deposit");
        Assert.assertEquals(currencyValue(overview.balanceFor(funding)), before - 100.0, 0.001, "Funding account should be reduced by $100");
    }

    @Test(description = "AUTO_18 | TC_014 | Req_006")
    public void testTotalBalanceCalculation() {
        ensureAccounts(2); // log in a customer with more than one account so the total is meaningful
        AccountsOverviewPage overview = new AccountsOverviewPage(driver).open();
        double sum = overview.accountBalances().stream().mapToDouble(Double::doubleValue).sum();
        Assert.assertEquals(currencyValue(overview.totalAmount()), sum, 0.01, "Displayed total should equal the sum of listed account balances");
    }

    @Test(description = "AUTO_19 | TC_016 | Req_007")
    public void testOpenAccountDetails() {
        String account = firstAccount();
        AccountDetailsPage details = new AccountsOverviewPage(driver).open().openAccount(account);
        Assert.assertEquals(details.accountId(), account, "Account details should show the selected account number");
        Assert.assertFalse(details.accountType().isBlank(), "Account details should display the account type");
        Assert.assertTrue(details.balance().contains("$"), "Account details should display the balance");
        Assert.assertTrue(details.availableBalance().contains("$"), "Account details should display the available balance");
    }

    @Test(description = "AUTO_20 | TC_019 | Req_008")
    public void testFilterActivityByCredit() {
        List<String> ids = ensureAccounts(2);
        AccountDetailsPage details = new AccountDetailsPage(driver).open(ids.get(1));
        details.filterActivity("All", "Credit");
        Assert.assertTrue(details.transactionTableText().contains("100.00"), "Credit filter should retain the opening-credit transaction");
        Assert.assertTrue(details.transactionTypes().stream().allMatch(type -> type.equalsIgnoreCase("Credit")),
                "Credit-filtered activity should contain only credit transactions");
    }

    @Test(description = "AUTO_55 | TC_011 | Req_005")
    public void testAllAccountsListedInOverview() {
        List<String> accounts = ensureAccounts(2);
        AccountsOverviewPage overview = new AccountsOverviewPage(driver).open();
        String table = overview.tableText();
        Assert.assertTrue(table.contains("Account") && table.contains("Balance") && table.contains("Available Amount"),
                "Overview should show account, balance, and available amount columns");
        Assert.assertTrue(overview.accountNumbers().containsAll(accounts), "Overview should list every customer account");
    }

    @Test(description = "AUTO_56 | TC_020 | Req_008")
    public void testFilterActivityByDebit() {
        String account = ensureAccounts(2).get(0);
        AccountDetailsPage details = new AccountDetailsPage(driver).open(account);
        details.filterActivity("All", "Debit");
        Assert.assertTrue(details.transactionTypes().stream().allMatch(type -> type.equalsIgnoreCase("Debit")),
                "Debit-filtered activity should contain only debit transactions");
        Assert.assertFalse(details.transactionTypes().isEmpty(), "Prepared account should have debit activity");
    }
}
