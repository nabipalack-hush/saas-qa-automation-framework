package com.qa.ui.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.WebElement;
import java.util.List;

/**
 * SaaS dashboard page — main landing after login.
 */
public class DashboardPage extends BasePage {

    private static final String PATH = "/dashboard";

    @FindBy(css = "h1.dashboard-title")
    private WebElement dashboardTitle;

    @FindBy(css = ".nav-menu a")
    private List<WebElement> navLinks;

    @FindBy(css = ".user-avatar")
    private WebElement userAvatar;

    @FindBy(css = ".notification-badge")
    private WebElement notificationBadge;

    public String getTitle() {
        return waitForVisible(By.cssSelector("h1.dashboard-title")).getText();
    }

    public boolean isUserLoggedIn() {
        return userAvatar.isDisplayed();
    }

    public int getNavItemCount() {
        return navLinks.size();
    }

    public DashboardPage clickNavItem(String label) {
        navLinks.stream()
                .filter(el -> el.getText().equalsIgnoreCase(label))
                .findFirst()
                .ifPresent(WebElement::click);
        log.info("Clicked nav item: {}", label);
        return this;
    }

    public LoginPage logout() {
        click(By.cssSelector("[data-testid='logout']"));
        log.info("Logged out");
        return new LoginPage();
    }

    @Override
    public boolean isLoaded() {
        return getCurrentUrl().contains(PATH);
    }
}
