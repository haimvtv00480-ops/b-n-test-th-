package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {
    private static final By USERNAME_INPUT = By.id("username");
    private static final By PASSWORD_INPUT = By.id("password");
    private static final By LOGIN_BUTTON = By.id("btn-login");
    private static final By REGISTER_LINK = By.id("link-register");
    private static final By ERROR_MSG = By.id("error-msg");
    private static final By SUCCESS_MSG = By.id("success-msg");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open(String baseUrl) {
        driver.get(baseUrl + "/login");
        waitVisible(USERNAME_INPUT);
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(LOGIN_BUTTON);
    }

    public RegisterPage goToRegister() {
        click(REGISTER_LINK);
        return new RegisterPage(driver);
    }

    public boolean isErrorDisplayed() {
        return isDisplayed(ERROR_MSG);
    }

    public String getErrorMessage() {
        return getTextIfPresent(ERROR_MSG);
    }

    public boolean isSuccessDisplayed() {
        return isDisplayed(SUCCESS_MSG);
    }

    public String getSuccessMessage() {
        return getTextIfPresent(SUCCESS_MSG);
    }

    public boolean isAtLoginPage() {
        return driver.getCurrentUrl().contains("/login") && isDisplayed(LOGIN_BUTTON);
    }
}
