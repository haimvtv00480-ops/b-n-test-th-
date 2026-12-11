package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class BooksPage extends BasePage {
    private static final By WELCOME_USER = By.id("welcome-user");
    private static final By LOGOUT_BUTTON = By.id("btn-logout");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    private static final By CODE_INPUT = By.id("code");
    private static final By TITLE_INPUT = By.id("title");
    private static final By PRICE_INPUT = By.id("price");
    private static final By COPIES_INPUT = By.id("copies");
    private static final By CATEGORY_INPUT = By.id("category");
    private static final By SAVE_BUTTON = By.id("btn-save");
    private static final By RESET_BUTTON = By.id("btn-reset");

    private static final By SEARCH_INPUT = By.id("search-input");
    private static final By SEARCH_BUTTON = By.id("btn-search");
    private static final By BOOK_TABLE = By.id("book-table");

    public BooksPage(WebDriver driver) {
        super(driver);
    }

    public BooksPage open(String baseUrl) {
        driver.get(baseUrl + "/books");
        return this;
    }

    public String getWelcomeText() {
        return waitVisible(WELCOME_USER).getText().trim();
    }

    public boolean isLoaded() {
        return driver.getCurrentUrl().contains("/books") && isDisplayed(BOOK_TABLE);
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        return new LoginPage(driver);
    }

    public void saveBook(String code, String title, String price, String copies, String category) {
        type(CODE_INPUT, code);
        type(TITLE_INPUT, title);
        type(PRICE_INPUT, price);
        type(COPIES_INPUT, copies);
        type(CATEGORY_INPUT, category);
        click(SAVE_BUTTON);
    }

    public void updateTitleAndSave(String newTitle) {
        type(TITLE_INPUT, newTitle);
        click(SAVE_BUTTON);
    }

    public void resetForm() {
        click(RESET_BUTTON);
    }

    public void search(String keyword) {
        type(SEARCH_INPUT, keyword);
        click(SEARCH_BUTTON);
    }

    public int getBookRowCount() {
        waitVisible(BOOK_TABLE);
        return driver.findElements(By.cssSelector("#book-table tbody tr[data-book-code]")).size();
    }

    public boolean hasBookCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-book-code='" + code + "']")).isEmpty();
    }

    public String getBookTitleByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-book-code='" + code + "']"));
        return row.findElements(By.tagName("td")).get(2).getText().trim();
    }

    public String getBookIdByCode(String code) {
        WebElement row = waitVisible(By.cssSelector("tr[data-book-code='" + code + "']"));
        return row.findElements(By.tagName("td")).get(0).getText().trim();
    }

    public void clickEditById(String id) {
        click(By.id("btn-edit-" + id));
    }

    public void clickDeleteById(String id) {
        click(By.id("btn-delete-" + id));
    }

    public boolean isSuccessDisplayed() {
        return isDisplayed(SUCCESS_MSG);
    }

    public String getSuccessMessage() {
        return getTextIfPresent(SUCCESS_MSG);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MSG);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_MSG);
    }
}
