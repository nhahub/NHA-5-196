package com.parabank.tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import com.parabank.components.HeaderComponent;
import com.parabank.pages.LoginPage;
import com.parabank.pages.ParasoftProductsPage;
import com.parabank.pages.ParasoftSearchPage;

public class NavigationSearchTest extends BaseTest {
    @Test(description = "AUTO_47 | TC_393 | Req_123")
    public void testRedirectProductsHeaderLink() {
        new LoginPage(driver).open();
        new HeaderComponent(driver).openProducts();
        Assert.assertTrue(wait.until(d -> d.getCurrentUrl().startsWith("https://www.parasoft.com/products/")),
                "Header Products link should navigate to the Parasoft products page");
    }

    @Test(description = "AUTO_48 | TC_429 | Req_136")
    public void testSearchExistingTerm() {
        ParasoftSearchPage page = new ParasoftSearchPage(driver).open();
        page.search("SOAtest");
        Assert.assertFalse(page.hasErrorPage(), "Parasoft search should not return an error page");
        Assert.assertTrue(page.searchResultsText().toLowerCase().contains("soatest")
                        || page.hasResults() && page.pageText().toLowerCase().contains("soatest"),
                "Search should return results related to SOAtest");
    }

    @Test(description = "AUTO_49 | TC_430 | Req_136")
    public void testSearchNonExistentTerm() {
        String term = "no-result-" + System.currentTimeMillis() + "-xqz";
        ParasoftSearchPage page = new ParasoftSearchPage(driver).open();
        page.search(term);
        Assert.assertFalse(page.hasErrorPage(), "Empty search result should not crash or show an error page");
        Assert.assertTrue(page.hasNoResultsMessage() || !page.hasResults(),
                "A non-existent search term should show no results");
    }

    @Test(description = "AUTO_50 | TC_443 | Req_140")
    public void testFilterProductCategoryTabs() {
        ParasoftProductsPage page = new ParasoftProductsPage(driver).open();
        Assert.assertFalse(page.categoryTabs().isEmpty(), "Products page should expose product category tabs");
        int tabCount = page.categoryTabs().size();
        int selectedTabs = 0;
        for (int index = 0; index < tabCount; index++) {
            page.selectCategoryTab(index);
            Assert.assertTrue(page.hasProductCards(), "Each selected product category should display product cards");
            Assert.assertFalse(page.activeTabLabels().isEmpty(), "Selected category should be visibly highlighted");
            selectedTabs++;
        }
        Assert.assertTrue(selectedTabs > 0, "At least one product category tab should be selectable");
    }
}
