package com.automation.listeners;

import com.automation.base.BaseTest;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

public class TestListener implements ITestListener {
    
    @Override
    public void onTestStart(ITestResult result) {
        BaseTest.getTest().info("Test Started: " + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        BaseTest.getTest().pass("Test Passed");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        BaseTest.getTest().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        BaseTest.getTest().skip("Test Skipped: " + (result.getThrowable() != null ? result.getThrowable().getMessage() : ""));
    }

    @Override
    public void onStart(ITestContext context) {
        // Not used
    }

    @Override
    public void onFinish(ITestContext context) {
        // Not used
    }
}
