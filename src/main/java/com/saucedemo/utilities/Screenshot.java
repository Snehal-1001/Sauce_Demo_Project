package com.saucedemo.utilities;

import java.io.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import org.apache.commons.io.FileUtils;
import org.openqa.selenium.*;

public class Screenshot {
    static String projectPath = System.getProperty("user.dir");

    public static String Capture(WebDriver driver, String testName) throws IOException {
        File src = ((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
        String safeTestName = testName.replaceAll("[^a-zA-Z0-9_]", "_");
        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss").format(new Date());
        String dest = projectPath + "/src/test/resources/Screenshots/" + safeTestName + "_" + timestamp + ".png";
        File destFile = new File(dest);
        FileUtils.copyFile(src, destFile);
        return dest;
    }
}
