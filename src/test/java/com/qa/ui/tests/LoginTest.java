package com.qa.ui.tests;

import com.qa.ui.pages.LoginPage;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import org.testng.annotations.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Login UI test suite.
 * Covers valid login, invalid login, and empty field validation.
 */
@Feature("Authentication")
public class LoginTest extends BaseUITest {

    @Test(groups = {"smoke", "regression"})
    @Severity(SeverityLevel.BLOCKER)
    @Description("Valid credentials redirect user to dashboard")
    public void validLogin_redirectsToDashboard() {
        var dashboard = new LoginPage()
                .open()
                .login("eve.holt@reqres.in", "cityslicka")
                .clickLogin();

        assertThat(dashboard.isLoaded())
                .as("Dashboard should be loaded after valid login")
                .isTrue();
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.CRITICAL)
    @Description("Invalid credentials show error message — no redirect")
    public void invalidLogin_showsErrorMessage() {
        String error = new LoginPage()
                .open()
                .login("bad@email.com", "wrongpassword")
                .clickLoginExpectingError()
                .getErrorMessage();

        assertThat(error).isNotBlank();
        log.info("Error message displayed: {}", error);
    }

    @Test(groups = {"regression"})
    @Severity(SeverityLevel.NORMAL)
    @Description("Submitting empty form shows validation errors")
    public void emptyLogin_showsValidationError() {
        String error = new LoginPage()
                .open()
                .clickLoginExpectingError()
                .getErrorMessage();

        assertThat(error).isNotBlank();
    }
}
