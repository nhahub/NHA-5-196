package com.parabank.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.pages.AccountDetailsPage;
import com.parabank.pages.AccountsOverviewPage;
import com.parabank.pages.BillPayPage;

public class BillPayTest extends BaseTest {
    private String fundingAccount;

    private BillPayPage filledBillPayPage(String name, String account, String verify, String amount) {
        fundingAccount = firstAccount();
        BillPayPage page = new BillPayPage(driver).open();
        page.fillPaymentForm(name, street, city, state, zip, phone, account, verify, amount);
        return page;
    }

    @Test(description = "AUTO_29 | TC_041 | Req_014")
    public void testValidBillPayment() {
        BillPayPage page = filledBillPayPage("Electric Company", "123456789", "123456789", "25.00");
        page.submit(fundingAccount);
        String result = page.text();
        Assert.assertTrue(result.contains("Bill Payment Complete"), "Valid bill payment should complete");
        Assert.assertTrue(result.contains("Electric Company") && result.contains("25.00") && result.contains(fundingAccount),
                "Confirmation should show payee, amount, and funding account");
    }

    @Test(description = "AUTO_30 | TC_043 | Req_015")
    public void testBillPayEmptyPayeeName() {
        BillPayPage page = filledBillPayPage("", "123456789", "123456789", "5.00");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Payment without a payee name should not complete");
        Assert.assertTrue(page.payeeNameError().toLowerCase().contains("required"), "Payee name should show its field-specific error");
    }

    @Test(description = "AUTO_31 | TC_049 | Req_015")
    public void testBillPayEmptyAccountNumber() {
        BillPayPage page = filledBillPayPage("Utility", "", "", "5.00");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Payment without an account number should not complete");
        Assert.assertTrue(page.payeeAccountError().toLowerCase().contains("required"), "Payee account should show its field-specific error");
    }

    @Test(description = "AUTO_32 | TC_051 | Req_015")
    public void testBillPayEmptyAmount() {
        BillPayPage page = filledBillPayPage("Utility", "123456789", "123456789", "");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Payment without an amount should not complete");
        Assert.assertTrue(page.amountError().toLowerCase().contains("required"), "Amount should show its field-specific error");
    }

    @Test(description = "AUTO_33 | TC_053 | Req_016")
    public void testBillPayMismatchedAccounts() {
        BillPayPage page = filledBillPayPage("Utility", "123456789", "987654321", "5.00");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Mismatched account numbers should not be paid");
        Assert.assertTrue(page.text().toLowerCase().contains("match") || page.text().toLowerCase().contains("error"),
                "Mismatched account numbers should show a validation error");
    }

    @Test(description = "AUTO_34 | TC_054 | Req_016")
    public void testBillPayNonNumericAccount() {
        BillPayPage page = filledBillPayPage("Utility", "accountABC", "accountABC", "5.00");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Non-numeric payee account should not be paid");
        Assert.assertTrue(page.text().toLowerCase().contains("invalid") || page.text().toLowerCase().contains("error")
                        || page.payeeAccountError().length() > 0,
                "Non-numeric payee account should show a validation error");
    }

    @Test(description = "AUTO_35 | TC_063 | Req_017")
    public void testBillPayNonNumericAmount() {
        BillPayPage page = filledBillPayPage("Utility", "123456789", "123456789", "abc");
        page.submit(fundingAccount);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Non-numeric payment amount should not complete");
        Assert.assertTrue(page.text().toLowerCase().contains("invalid") || page.text().toLowerCase().contains("error")
                        || page.amountError().length() > 0,
                "Non-numeric payment amount should show a validation error");
    }

    @Test(description = "AUTO_36 | TC_066 | Req_018")
    public void testBillPayDebitTransactionRecorded() {
        String account = firstAccount();
        double before = currencyValue(new AccountsOverviewPage(driver).open().balanceFor(account));
        BillPayPage page = filledBillPayPage("Electric Company", "123456789", "123456789", "12.34");
        page.submit(fundingAccount);
        Assert.assertTrue(page.text().contains("Bill Payment Complete"), "Valid bill payment should succeed before checking its transaction");
        AccountDetailsPage details = new AccountDetailsPage(driver).open(account);
        Assert.assertTrue(details.transactionTableText().contains("Bill Payment"), "Account activity should record a bill-payment debit");
        Assert.assertEquals(currencyValue(details.balance()), before - 12.34, 0.001, "Bill payment should reduce the funding account balance");
    }

    @Test(description = "AUTO_58 | TC_052 | Req_015")
    public void testBillPayAllFieldsEmpty() {
        String account = firstAccount();
        BillPayPage page = new BillPayPage(driver).open();
        page.submit(account);
        Assert.assertFalse(page.text().contains("Bill Payment Complete"), "Empty bill-pay form should not complete a payment");
        Assert.assertTrue(page.payeeNameError().toLowerCase().contains("required"), "Empty form should report missing payee name");
        Assert.assertTrue(page.payeeAccountError().toLowerCase().contains("required"), "Empty form should report missing account number");
        Assert.assertTrue(page.amountError().toLowerCase().contains("required"), "Empty form should report missing amount");
    }
}
