package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.pagefactory.AjaxElementLocatorFactory;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.automation.testdata.LoginTestData;

import java.time.Duration;

public class LoginPage {
    
    private final WebDriver driver;
    private final WebDriverWait wait;
    
    // Locators using PageFactory
    @FindBy(id = "username")
    private WebElement usernameField;
    
    @FindBy(id = "password")
    private WebElement passwordField;
    
    @FindBy(id = "submit")
    private WebElement loginButton;
    
    @FindBy(id = "error")
    private WebElement errorMessage;
    
    @FindBy(xpath = "//h1[contains(@class,'post-title')]")
    private WebElement successMessage;
    
    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        PageFactory.initElements(new AjaxElementLocatorFactory(driver, 10), this);
    }
    
    public void login(String username, String password) {
        try {
            waitForPageToLoad();
            enterUsername(username);
            enterPassword(password);
            clickLogin();
            // Wait for either success or error state
            try {
                wait.until(driver -> isLoggedInSuccessfully() || isErrorMessageDisplayed());
            } catch (TimeoutException e) {
                // Continue execution even if the condition times out
            }
        } catch (Exception e) {
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }
    
    public void enterUsername(String username) {
        usernameField.clear();
        usernameField.sendKeys(username);
    }
    
    public void enterPassword(String password) {
        passwordField.clear();
        passwordField.sendKeys(password);
    }
    
    public void clickLogin() {
        loginButton.click();
    }
    
    public String getErrorMessage() {
        wait.until(ExpectedConditions.visibilityOf(errorMessage));
        return errorMessage.getText();
    }
    
    public boolean isLoginPageDisplayed() {
        try {
            wait.until(ExpectedConditions.visibilityOf(usernameField));
            wait.until(ExpectedConditions.visibilityOf(passwordField));
            wait.until(ExpectedConditions.elementToBeClickable(loginButton));
            return true;
        } catch (Exception e) {
            return false;
        }
    }
    
    private void waitForPageToLoad() {
        try {
            ExpectedCondition<Boolean> pageLoadCondition = driver ->
                ((JavascriptExecutor) driver).executeScript("return document.readyState").equals("complete");
            wait.until(pageLoadCondition);
        } catch (Exception e) {
            // Continue execution even if the page load check fails
        }
    }
    
    public boolean isErrorMessageDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(errorMessage)).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
    
    public boolean isLoggedInSuccessfully() {
        try {
            return wait.until(ExpectedConditions.visibilityOf(successMessage))
                     .getText().contains("Logged In Successfully");
        } catch (Exception e) {
            return false;
        }
    }
    
    
    public boolean isLogoutButtonDisplayed() {
        // Check for logout button
        return driver.findElements(By.xpath("//a[contains(@class,'wp-block-button__link') and contains(text(),'Log out')]")).size() > 0;
    }
    
    /**
     * Verifies that the login page is displayed
     * @throws AssertionError if the login page is not displayed
     */
    public void verifyLoginPageIsDisplayed() {
        if (!isLoginPageDisplayed()) {
            throw new AssertionError("Login page is not displayed");
        }
    }
    
    /**
     * Performs login with the provided test data
     * @param loginData The login test data
     */
    public void performLogin(LoginTestData loginData) {
        try {
            waitForPageToLoad();
            enterUsername(loginData.getUsername());
            enterPassword(loginData.getPassword());
            clickLogin();
            
            // Wait for either success or error state
            try {
                wait.until(driver -> isLoggedInSuccessfully() || isErrorMessageDisplayed());
            } catch (TimeoutException e) {
                // Continue execution even if the condition times out
            }
        } catch (Exception e) {
            throw new RuntimeException("Login failed: " + e.getMessage(), e);
        }
    }
    
    /**
     * Verifies that login was successful
     * @throws AssertionError if login was not successful
     */
    public void verifySuccessfulLogin() {
        if (!isLoggedInSuccessfully()) {
            throw new AssertionError("User was not logged in successfully");
        }
        
        if (!driver.getCurrentUrl().contains("logged-in-successfully")) {
            throw new AssertionError("URL does not contain 'logged-in-successfully' after login");
        }
        
        if (!isLogoutButtonDisplayed()) {
            throw new AssertionError("Logout button is not displayed after successful login");
        }
    }
    
    /**
     * Verifies that login failed with the expected error message
     * @param expectedErrorMessage The expected error message
     * @throws AssertionError if the error message is not as expected
     */
    public void verifyLoginFailed(String expectedErrorMessage) {
        if (!isErrorMessageDisplayed()) {
            throw new AssertionError("Error message is not displayed for failed login");
        }
        
        String actualErrorMessage = getErrorMessage();
        if (!actualErrorMessage.contains(expectedErrorMessage)) {
            throw new AssertionError(String.format(
                "Expected error message not found. Actual: '%s', Expected to contain: '%s'", 
                actualErrorMessage, expectedErrorMessage));
        }
    }
}
