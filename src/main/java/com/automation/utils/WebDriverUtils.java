package com.automation.utils;

import com.automation.base.BaseTest;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class WebDriverUtils {
    
    public static void click(By locator) {
        waitForElementToBeClickable(locator).click();
    }
    
    public static void sendKeys(By locator, String text) {
        WebElement element = waitForElementToBeVisible(locator);
        element.clear();
        element.sendKeys(text);
    }
    
    public static String getText(By locator) {
        return waitForElementToBeVisible(locator).getText();
    }
    
    public static WebElement waitForElementToBeVisible(By locator) {
        return new WebDriverWait(BaseTest.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.visibilityOfElementLocated(locator));
    }
    
    public static WebElement waitForElementToBeClickable(By locator) {
        return new WebDriverWait(BaseTest.getDriver(), Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(locator));
    }
    
    public static boolean isElementDisplayed(By locator) {
        try {
            return BaseTest.getDriver().findElement(locator).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }
}
