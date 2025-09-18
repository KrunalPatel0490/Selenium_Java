package com.automation.testdata;

public class LoginTestData {
    private String testCaseId;
    private String testCaseDescription;
    private String username;
    private String password;
    private String expectedErrorMessage;
    private boolean validCredentials;

    // Getters and Setters
    public String getTestCaseId() {
        return testCaseId;
    }

    public void setTestCaseId(String testCaseId) {
        this.testCaseId = testCaseId;
    }

    public String getTestCaseDescription() {
        return testCaseDescription;
    }

    public void setTestCaseDescription(String testCaseDescription) {
        this.testCaseDescription = testCaseDescription;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getExpectedErrorMessage() {
        return expectedErrorMessage;
    }

    public void setExpectedErrorMessage(String expectedErrorMessage) {
        this.expectedErrorMessage = expectedErrorMessage;
    }

    public boolean isValidCredentials() {
        return validCredentials;
    }

    public void setValidCredentials(boolean validCredentials) {
        this.validCredentials = validCredentials;
    }

    @Override
    public String toString() {
        return "LoginTestData{" +
                "testCaseId='" + testCaseId + '\'' +
                ", testCaseDescription='" + testCaseDescription + '\'' +
                ", username='" + username + '\'' +
                ", password='" + password.replaceAll(".", "*") + '\'' + // Mask password in logs
                ", expectedErrorMessage='" + expectedErrorMessage + '\'' +
                ", validCredentials=" + validCredentials +
                '}';
    }
}
