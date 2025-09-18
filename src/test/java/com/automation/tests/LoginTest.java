package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.testdata.LoginTestData;
import com.automation.testdata.TestDataProvider;
import com.aventstack.extentreports.Status;
import org.testng.annotations.Test;

import java.util.Map;

public class LoginTest extends BaseTest {

    @Test(dataProvider = "loginTestData", dataProviderClass = TestDataProvider.class,
          description = "Data-driven login tests with various test cases")
    public void testLoginWithDataProvider(Map<String, String> testData) {
        // Create test data object
        LoginTestData loginData = createTestData(testData);
        
        logTestStart(loginData);
        
        try {
            // Execute login with test data
            loginPage.performLogin(loginData);
            
            if (loginData.isValidCredentials()) {
                verifySuccessfulLogin(loginData);
            } else {
                verifyFailedLogin(loginData);
            }
            
        } catch (Exception e) {
            handleTestFailure(loginData, e);
            throw e;
        }
    }
    
    private LoginTestData createTestData(Map<String, String> testData) {
        LoginTestData loginData = new LoginTestData();
        loginData.setTestCaseId(testData.get("TestCaseID"));
        loginData.setTestCaseDescription(testData.get("Description"));
        loginData.setUsername(testData.get("Username"));
        loginData.setPassword(testData.get("Password"));
        loginData.setExpectedErrorMessage(testData.get("ExpectedErrorMessage"));
        
        String validCreds = testData.get("ValidCredentials");
        loginData.setValidCredentials(validCreds != null && Boolean.parseBoolean(validCreds));
        
        return loginData;
    }
    
    private void logTestStart(LoginTestData loginData) {
        test.get().log(Status.INFO, 
            String.format("Executing test case %s: %s", 
                loginData.getTestCaseId(), 
                loginData.getTestCaseDescription()));
    }
    
    private void verifySuccessfulLogin(LoginTestData loginData) {
        loginPage.verifySuccessfulLogin();
        test.get().log(Status.PASS, 
            String.format("Test case %s passed: %s", 
                loginData.getTestCaseId(), 
                loginData.getTestCaseDescription()));
    }
    
    private void verifyFailedLogin(LoginTestData loginData) {
        loginPage.verifyLoginFailed(loginData.getExpectedErrorMessage());
        test.get().log(Status.PASS, 
            String.format("Negative test case %s passed: %s", 
                loginData.getTestCaseId(), 
                loginData.getTestCaseDescription()));
    }
    
    private void handleTestFailure(LoginTestData loginData, Exception e) {
        test.get().log(Status.FAIL, 
            String.format("Test case %s failed: %s", 
                loginData.getTestCaseId(), 
                e.getMessage()));
    }
}
