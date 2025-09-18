package com.automation.base;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;

import com.automation.pages.LoginPage;
import com.automation.utils.ConfigManager;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.OutputType;
import java.util.Base64;

import java.lang.reflect.Method;
import java.time.Duration;

public abstract class BaseTest {
    protected static String baseUrl;
    protected LoginPage loginPage;
    protected static ExtentReports extent;
    protected static ThreadLocal<WebDriver> driver = new ThreadLocal<>();
    protected static ThreadLocal<ExtentTest> test = new ThreadLocal<>();
    protected static ThreadLocal<ExtentTest> node = new ThreadLocal<>();
    
    public static WebDriver getDriver() {
        return driver.get();
    }

    @BeforeSuite
    public void setUpSuite() {
        ExtentSparkReporter htmlReporter = new ExtentSparkReporter("test-output/ExtentReport.html");
        htmlReporter.config().setDocumentTitle("Automation Report");
        htmlReporter.config().setReportName("Test Execution Report");
        
        extent = new ExtentReports();
        extent.attachReporter(htmlReporter);
    }

    @BeforeSuite
    public void loadConfig() {
        // Load configuration before any tests run
        ConfigManager config = ConfigManager.getInstance();
        baseUrl = config.getBaseUrl();
    }
    
    @BeforeMethod
    @Parameters({"browser"})
    public void setUp(@Optional("chrome") String browser, Method method, ITestResult result) {
        initializeDriver(browser, method);
        navigateToBaseUrl();
    }
    
    /**
     * Initializes the WebDriver with the specified browser
     * @param browser The browser to use for testing
     * @param method The test method being executed
     */
    protected void initializeDriver(String browser, Method method) {
        try {
            // Clean up any existing test data from previous runs
            cleanupThreadLocalData();
            
            // Create new test instance for ExtentReports
            ExtentTest parent = extent.createTest(method.getName());
            test.set(parent);
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize test: " + e.getMessage(), e);
        }
        
        try {
            if (browser.equalsIgnoreCase("chrome")) {
                // Ensure WebDriverManager is set up
                WebDriverManager.chromedriver().setup();
                
                // Configure Chrome options
                ChromeOptions options = new ChromeOptions();
                options.addArguments("--start-maximized");
                options.addArguments("--remote-allow-origins=*");
                options.addArguments("--no-sandbox");
                options.addArguments("--disable-dev-shm-usage");
                
                if (System.getProperty("headless") != null && 
                    System.getProperty("headless").equalsIgnoreCase("true")) {
                    options.addArguments("--headless=new");
                }
                
                // Create new WebDriver instance
                WebDriver webDriver = new ChromeDriver(options);
                
                try {
                    // Configure timeouts
                    webDriver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
                    webDriver.manage().timeouts().scriptTimeout(Duration.ofSeconds(30));
                    webDriver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
                    
                    // Set window size based on mode
                    if (options.getBrowserName().equalsIgnoreCase("chrome-headless")) {
                        webDriver.manage().window().setSize(new Dimension(1920, 1080));
                    } else {
                        webDriver.manage().window().maximize();
                    }
                    
                    // Store the WebDriver instance in ThreadLocal
                    driver.set(webDriver);
                } catch (Exception e) {
                    // If anything fails after WebDriver creation, ensure it's properly closed
                    try {
                        webDriver.quit();
                    } catch (Exception ex) {
                        System.err.println("Error while cleaning up WebDriver after initialization failure: " + ex.getMessage());
                    }
                    throw e;
                }
            }
        } catch (Exception e) {
            // Clean up any partially initialized resources
            cleanupThreadLocalData();
            throw new RuntimeException("Failed to initialize WebDriver for test: " + method.getName(), e);
        }
    }
    
    /**
     * Navigates to the base URL and initializes the login page
     */
    protected void navigateToBaseUrl() {
        try {
            getDriver().get(baseUrl);
            loginPage = new LoginPage(getDriver());
            loginPage.verifyLoginPageIsDisplayed();
        } catch (Exception e) {
            throw new RuntimeException("Failed to navigate to base URL: " + baseUrl, e);
        }
    }


    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        try {
            if (result.getStatus() == ITestResult.FAILURE) {
                test.get().fail(result.getThrowable());
                // Capture screenshot on failure
                captureScreenshot(result.getMethod().getMethodName());
            } else if (result.getStatus() == ITestResult.SKIP) {
                test.get().skip("Test skipped: " + result.getName());
            } else {
                test.get().pass("Test passed");
            }
        } catch (Exception e) {
            System.err.println("Error during test teardown: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Get the current thread's WebDriver instance
            WebDriver currentDriver = getDriver();
            if (currentDriver != null) {
                try {
                    // Quit only the current thread's WebDriver instance
                    currentDriver.quit();
                } catch (Exception e) {
                    System.err.println("Error while quitting WebDriver: " + e.getMessage());
                } finally {
                    // Always remove the current thread's reference
                    driver.remove();
                }
            }
            // Clean up test and node references
            if (test.get() != null) {
                test.remove();
            }
            if (node.get() != null) {
                node.remove();
            }
        }
    }

    @AfterSuite
    public void tearDownSuite() {
        if (extent != null) {
            extent.flush();
        }
    }

    protected void captureScreenshot(String methodName) {
        try {
            if (getDriver() != null) {
                TakesScreenshot ts = (TakesScreenshot) getDriver();
                byte[] screenshot = ts.getScreenshotAs(OutputType.BYTES);
                test.get().addScreenCaptureFromBase64String(
                    Base64.getEncoder().encodeToString(screenshot),
                    methodName + "_screenshot"
                );
            }
        } catch (Exception e) {
            System.err.println("Failed to capture screenshot: " + e.getMessage());
        }
    }
    
    
    public static ExtentTest getTest() {
        return test.get();
    }
    
    public static ExtentTest getNode() {
        return node.get();
    }
    
    /**
     * Cleans up all ThreadLocal data to prevent memory leaks and ensure clean test state
     */
    private void cleanupThreadLocalData() {
        try {
            // Clean up WebDriver
            WebDriver currentDriver = driver.get();
            if (currentDriver != null) {
                try {
                    currentDriver.quit();
                } catch (Exception e) {
                    System.err.println("Error while cleaning up WebDriver: " + e.getMessage());
                } finally {
                    driver.remove();
                }
            }
            
            // Clean up ExtentTest instances
            if (test.get() != null) {
                test.remove();
            }
            
            // Clean up node references
            if (node.get() != null) {
                node.remove();
            }
        } catch (Exception e) {
            System.err.println("Error during ThreadLocal cleanup: " + e.getMessage());
        }
    }
}
