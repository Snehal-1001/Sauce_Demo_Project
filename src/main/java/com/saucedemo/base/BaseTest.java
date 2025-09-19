package com.saucedemo.base;


import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.*;
import com.aventstack.extentreports.*;
import com.saucedemo.utilities.ExtentManager;

import io.github.bonigarcia.wdm.WebDriverManager;

public class BaseTest {
    protected WebDriver driver;
    protected ExtentReports extent;
    protected ExtentTest test;

    @BeforeSuite
    public void setupReport() {
    	System.out.println("Before Suite");
        extent = ExtentManager.getinstance();
    }

    @BeforeMethod
    public void setup() {
    	System.out.println("Before method");
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        Map<String, Object> prefs = new HashMap<>();
	    prefs.put("credentials_enable_service", false);
	    prefs.put("profile.password_manager_enabled", false);
	    options.setExperimentalOption("prefs", prefs);

	    // ✅ Additional flags to disable infobars, extensions, and use incognito
	    options.addArguments("--disable-notifications");
	    options.addArguments("--disable-infobars");
	    options.addArguments("--disable-extensions");
	    options.addArguments("--incognito");  // <<< Important to avoid browser remembering stuff
        
        driver = new ChromeDriver(options);
        driver.manage().window().maximize();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
        driver.get("https://www.saucedemo.com/");
    }

    @AfterMethod
    public void teardown() {
    	System.out.println("After method");
        driver.quit();
    }

    @AfterSuite
    public void flushReport() {
    	System.out.println("After Suite");
        extent.flush();
    }
}
