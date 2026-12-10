package com.parabank.pages;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ParasoftSearchPage extends BasePage {
    public ParasoftSearchPage(WebDriver driver) {
        super(driver);
    }

    public ParasoftSearchPage open() {
        driver.get("https://www.parasoft.com/");
        return this;
    }

    public void search(String term) {
        driver.get("https://www.parasoft.com/?s="
                + URLEncoder.encode(term, StandardCharsets.UTF_8));
        visible(By.tagName("body"));
        wait.until(d -> !d.findElement(By.tagName("body")).getText().isBlank());
    }

    public String pageText() {
        return driver.findElement(By.tagName("body")).getText();
    }

    public boolean hasResults() {
        return !driver.findElements(By.cssSelector(
                "main article, main [class*='search-result'], .search-results article, .search-result")).isEmpty();
    }

    public String searchResultsText() {
        return driver.findElements(By.cssSelector(
                "main article, main [class*='search-result'], .search-results, .search-result"))
                .stream().map(org.openqa.selenium.WebElement::getText)
                .collect(java.util.stream.Collectors.joining(" "));
    }

    public boolean hasNoResultsMessage() {
        String text = pageText().toLowerCase();
        return text.contains("no results") || text.contains("nothing found")
                || text.contains("no search results");
    }

    public boolean hasErrorPage() {
        String text = pageText().toLowerCase();
        return text.contains("internal server error") || text.contains("this site can’t be reached");
    }
}
