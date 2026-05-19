package com.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.WebElement;

/**
 * Login page — all locators and actions in one place.
 * If the login form changes, only this file needs updating.
 */
public class LoginPage extends BasePage {

    private static final String PATH = "/login";

    @FindBy(id = "email")
    private WebElement emailField;

    @FindBy(id = "password")
    private WebElement passwordField;

    @FindBy(css = "button[type='submit']")
    private WebElement loginButton;

    @FindBy(css = ".error-message")
    private WebElement errorMessage;

    public LoginPage open() {
        driver.get(com.qa.config.ConfigManager.getBaseUrl() + PATH);
        log.info("Opened LoginPage");
        return this;
    }

    public LoginPage enterEmail(String email) {
        emailField.clear();
        emailField.sendKeys(email);
        return this;
    }

    public LoginPage enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
        return this;
    }

    public DashboardPage clickLogin() {
        loginButton.click();
        log.info("Submitted login form");
        return new DashboardPage();
    }

    public LoginPage clickLoginExpectingError() {
        loginButton.click();
        return this;
    }

    public String getErrorMessage() {
        return waitForVisible(By.cssSelector(".error-message")).getText();
    }

    public LoginPage login(String email, String password) {
        return enterEmail(email).enterPassword(password);
    }

    @Override
    public boolean isLoaded() {
        return getCurrentUrl().contains(PATH);
    }
}
