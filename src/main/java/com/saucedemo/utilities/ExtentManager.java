package com.saucedemo.utilities;


import com.aventstack.extentreports.*;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;
    static String projectPath = System.getProperty("user.dir");

    public static ExtentReports getinstance() {
        if (extent == null) {
            String reportPath = projectPath + "\\src\\test\\resources\\Reports\\SauceDemoReport.html";
            ExtentSparkReporter spark = new ExtentSparkReporter(reportPath);
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }
}
