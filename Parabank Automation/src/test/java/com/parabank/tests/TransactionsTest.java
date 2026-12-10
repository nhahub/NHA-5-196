package com.parabank.tests;

import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.FindTransactionsPage;

public class TransactionsTest extends BaseTest {
    @Test(description = "AUTO_37 | TC_067 | Req_019")
    public void testFindTransactionByValidId() {
        List<String> accounts = ensureAccounts(2);
        String transactionId = firstTransactionId(accounts.get(0));
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(accounts.get(0));
        page.searchById(transactionId);
        Assert.assertTrue(page.resultCount() > 0, "A valid transaction ID should return a matching transaction");
    }

    @Test(description = "AUTO_38 | TC_072 | Req_020")
    public void testFindTransactionByValidDate() {
        String account = ensureAccounts(2).get(1);
        String date = new AccountDetailsPage(driver).open(account).firstTransactionDate().replace('/', '-');
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(account);
        page.searchByDate(date);
        Assert.assertTrue(page.resultCount() > 0, "A valid transaction date should return transactions for that date");
    }

    @Test(description = "AUTO_39 | TC_074 | Req_020")
    public void testFindTransactionInvalidDateFormat() {
        String account = ensureAccounts(1).get(0);
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(account);
        page.searchByDate("99-99-9999");
        Assert.assertTrue(page.text().toLowerCase().contains("invalid") || page.text().toLowerCase().contains("error"),
                "Invalid transaction date format should display a validation error");
    }

    @Test(description = "AUTO_40 | TC_085 | Req_021")
    public void testFindTransactionByDateRange() {
        String account = ensureAccounts(2).get(0);
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(account);
        page.searchByRange("01-01-2000", "12-31-2099");
        Assert.assertTrue(page.resultCount() > 0, "A broad valid date range should return prepared transactions");
    }

    @Test(description = "AUTO_41 | TC_090 | Req_022")
    public void testFindTransactionByExactAmount() {
        List<String> accounts = ensureAccounts(2);
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(accounts.get(0));
        page.searchByAmount("100");
        Assert.assertTrue(page.resultCount() > 0 && page.resultsText().contains("100.00"),
                "Exact amount search should return the prepared $100 account-opening transaction");
    }

    @Test(description = "AUTO_59 | TC_068 | Req_019")
    public void testFindTransactionNonExistentId() {
        String account = ensureAccounts(2).get(0);
        FindTransactionsPage page = new FindTransactionsPage(driver, username, password).open();
        page.selectAccount(account);
        page.searchById("999999999");
        Assert.assertEquals(page.resultCount(), 0, "A non-existent transaction ID should not list transactions");
    }
}
