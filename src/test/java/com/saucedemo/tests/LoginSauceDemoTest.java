package com.saucedemo.tests;

import org.testng.annotations.Test;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.*;
import org.testng.Assert;
import org.testng.annotations.*;
import com.saucedemo.base.BaseTest;
import com.saucedemo.pages.Login_PageFactory;
import com.saucedemo.utilities.ExcelUtiles;
import com.saucedemo.utilities.Screenshot;


public class LoginSauceDemoTest extends BaseTest {
    static String projectPath = System.getProperty("user.dir");
//1. Login & Logout Flow Test
    @Test(dataProvider = "logindata", enabled = true)
    public void TC051_loginAndLogoutFlow(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC051 - Login & Logout Flow Test");

        try {
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));

            if (driver.getCurrentUrl().contains("inventory.html")) {
                test.pass("✅ Login successful with user: " + username);

                driver.findElement(By.id("react-burger-menu-btn")).click();
                new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
                driver.findElement(By.id("logout_sidebar_link")).click();

                new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

                Assert.assertEquals(driver.getCurrentUrl(), "https://www.saucedemo.com/");
                test.pass("✅ Logout successful");
            } else {
                String path = Screenshot.Capture(driver, "LoginFail_" + username);
                test.fail("❌ Login failed")
                    .addScreenCaptureFromPath(path);

                Assert.fail("Login failed, inventory page not reached.");
            }
        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
    
    //----------------------------------------------------------------------------------

  //2. Add Item to Cart and Remove
    @Test(dataProvider = "logindata", enabled = true)
    public void TC052_addItemAndRemoveFromCart(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC052 - Add Item to Cart and Remove");

        try {
            // Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));

            // Add item to cart
            driver.findElement(By.xpath("//button[@id='add-to-cart-sauce-labs-backpack']")).click();
            String cartBadge = driver.findElement(By.className("shopping_cart_badge")).getText();
            Assert.assertEquals(cartBadge, "1");
            test.pass("✅ Item added to cart successfully.");

            // Remove item from cart
            driver.findElement(By.xpath("//button[@id='remove-sauce-labs-backpack']")).click();

            boolean cartBadgePresent = driver.findElements(By.className("shopping_cart_badge")).size() > 0;
            Assert.assertFalse(cartBadgePresent, "Cart count should return to zero.");
            test.pass("✅ Item removed from cart successfully.");

            // Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

            test.pass("✅ Logout successful after cart operations.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC052_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
 //-----------------------------------------------------------------------
//3. Apply Price Filter & Verify Order

    @Test(dataProvider = "logindata", enabled = true)
    public void TC053_applyPriceFilterAndVerifyOrder(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC053 - Apply Price Filter & Verify Order");

        try {
            // Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully.");

            // Apply price filter: Low to High
            WebElement filterDropdown = driver.findElement(By.className("product_sort_container"));
            Select select = new Select(filterDropdown);
            select.selectByVisibleText("Price (low to high)");
            test.pass("✅ Applied Price (low to high) filter.");

            Thread.sleep(2000);  // Wait for sorting to take effect

            // Verify ascending order of prices
            List<WebElement> priceElements = driver.findElements(By.className("inventory_item_price"));
            List<Double> prices = new ArrayList<>();

            for (WebElement priceElem : priceElements) {
                String priceText = priceElem.getText().replace("$", "").trim();
                prices.add(Double.parseDouble(priceText));
            }

            boolean isSorted = true;
            for (int i = 0; i < prices.size() - 1; i++) {
                if (prices.get(i) > prices.get(i + 1)) {
                    isSorted = false;
                    break;
                }
            }

            if (isSorted) {
                test.pass("✅ Prices are sorted in ascending order: " + prices);
            } else {
                String path = Screenshot.Capture(driver, "TC053_PriceSortFail_" + System.currentTimeMillis());
                test.fail("❌ Prices are NOT sorted correctly: " + prices)
                    .addScreenCaptureFromPath(path);
                Assert.fail("Prices are not sorted correctly");
            }

            // Add first item to cart
            driver.findElement(By.xpath("(//button[contains(@id,'add-to-cart')])[1]")).click();
            test.pass("✅ Added first item to cart.");

            // Open cart
            driver.findElement(By.className("shopping_cart_link")).click();
            test.pass("✅ Opened cart.");

            // Continue shopping
            driver.findElement(By.id("continue-shopping")).click();
            test.pass("✅ Clicked Continue Shopping.");

            // Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

            test.pass("✅ Logout successful after filter and cart operations.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC053_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
  //-------------------------------------------------------------------------------------
  //4.Cart Persistence Across Navigation

    @Test(dataProvider = "logindata", enabled = true)
    public void TC054_cartPersistenceAcrossNavigation(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC054 - Cart Persistence Across Navigation");

        try {
            // Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully.");

            // Add first item to cart
            driver.findElement(By.xpath("(//button[contains(@id,'add-to-cart')])[1]")).click();
            test.pass("✅ Added first item to cart.");

            // Go to cart page
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated to cart page.");

            int cartCountBefore = driver.findElements(By.className("cart_item")).size();

            // Navigate back to inventory
            driver.navigate().back();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Navigated back to inventory page.");

            // Navigate to cart page again
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated back to cart page.");

            int cartCountAfter = driver.findElements(By.className("cart_item")).size();

            // Verify persistence
            if (cartCountBefore == cartCountAfter && cartCountAfter == 1) {
                test.pass("✅ Cart contents persisted across navigation. Cart items count: " + cartCountAfter);
            } else {
                String path = Screenshot.Capture(driver, "TC054_CartPersistenceFail_" + System.currentTimeMillis());
                test.fail("❌ Cart did not persist. Before: " + cartCountBefore + ", After: " + cartCountAfter)
                    .addScreenCaptureFromPath(path);
                Assert.fail("Cart persistence failed");
            }

            // Continue shopping
            driver.findElement(By.id("continue-shopping")).click();
            test.pass("✅ Clicked Continue Shopping.");

            // Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

            test.pass("✅ Logout successful after cart persistence validation.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC054_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
//-----------------------------------------------------------------------------------------
 //5.Checkout Summary Price Calculation

   
    @Test(dataProvider = "logindata", enabled = true)
    public void TC055_checkoutSummaryPriceCalculation(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC055 - Checkout Summary Price Calculation");

        try {
            // Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully.");

            // Add Backpack and Bike Light to cart
            driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
            driver.findElement(By.id("add-to-cart-sauce-labs-bike-light")).click();
            test.pass("✅ Added Backpack and Bike Light to cart.");

            // Navigate to cart page
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated to cart page.");

            // Click Checkout
            driver.findElement(By.id("checkout")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("checkout-step-one.html"));
            test.pass("✅ Clicked Checkout.");

            // Enter firstName, lastName, postalCode from Excel
            driver.findElement(By.id("first-name")).sendKeys(firstName);
            driver.findElement(By.id("last-name")).sendKeys(lastName);
            driver.findElement(By.id("postal-code")).sendKeys(postalCode);
            test.pass("✅ Entered user information for checkout.");

            // Continue to summary
            driver.findElement(By.id("continue")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("checkout-step-two.html"));
            test.pass("✅ Proceeded to checkout summary page.");

            // Validate subtotal, tax, and total (same logic as before)
            String subtotalText = driver.findElement(By.className("summary_subtotal_label")).getText();
            String taxText = driver.findElement(By.className("summary_tax_label")).getText();
            String totalText = driver.findElement(By.className("summary_total_label")).getText();

            double subtotal = Double.parseDouble(subtotalText.replace("Item total: $", "").trim());
            double tax = Double.parseDouble(taxText.replace("Tax: $", "").trim());
            double total = Double.parseDouble(totalText.replace("Total: $", "").trim());

            double expectedSubtotal = 29.99 + 9.99;
            double expectedTax = Math.round(expectedSubtotal * 0.08 * 100.0) / 100.0;
            double expectedTotal = Math.round((expectedSubtotal + expectedTax) * 100.0) / 100.0;

            if (subtotal == expectedSubtotal && tax == expectedTax && total == expectedTotal) {
                test.pass("✅ Price calculation correct.");
            } else {
                String path = Screenshot.Capture(driver, "TC055_PriceMismatch_" + System.currentTimeMillis());
                test.fail("❌ Price mismatch.")
                    .addScreenCaptureFromPath(path);
                Assert.fail("Price calculation incorrect");
            }

            // Cancel & Logout
            driver.findElement(By.id("cancel")).click();
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

            test.pass("✅ Logout successful.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC055_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
//---------------------------------------------------------------------------------------------
  //6. Checkout Completion & Confirmation

  
    @Test(dataProvider = "logindata", enabled = true)
    public void TC056_checkoutCompletionAndConfirmation(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC056 - Checkout Completion & Confirmation");

        try {
            // 1-5. Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully.");

            // 6. Add 2 items to cart
            driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
            driver.findElement(By.id("add-to-cart-sauce-labs-bike-light")).click();
            test.pass("✅ Added Backpack and Bike Light to cart.");

            // 7. Navigate to cart page
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated to cart page.");

            // 8. Click Checkout
            driver.findElement(By.id("checkout")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("checkout-step-one.html"));
            test.pass("✅ Clicked Checkout.");

            // 9. Enter data
            driver.findElement(By.id("first-name")).sendKeys(firstName);
            driver.findElement(By.id("last-name")).sendKeys(lastName);
            driver.findElement(By.id("postal-code")).sendKeys(postalCode);
            test.pass("✅ Entered user information for checkout.");

            // 10. Click Continue
            driver.findElement(By.id("continue")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("checkout-step-two.html"));
            test.pass("✅ Proceeded to checkout summary page.");

            // 11. Validate subtotal, tax, and total
            String subtotalText = driver.findElement(By.className("summary_subtotal_label")).getText();
            String taxText = driver.findElement(By.className("summary_tax_label")).getText();
            String totalText = driver.findElement(By.className("summary_total_label")).getText();

            double subtotal = Double.parseDouble(subtotalText.replace("Item total: $", "").trim());
            double tax = Double.parseDouble(taxText.replace("Tax: $", "").trim());
            double total = Double.parseDouble(totalText.replace("Total: $", "").trim());

            double expectedSubtotal = 29.99 + 9.99;
            double expectedTax = Math.round(expectedSubtotal * 0.08 * 100.0) / 100.0;
            double expectedTotal = Math.round((expectedSubtotal + expectedTax) * 100.0) / 100.0;

            if (subtotal == expectedSubtotal && tax == expectedTax && total == expectedTotal) {
                test.pass("✅ Price calculation correct.");
            } else {
                String path = Screenshot.Capture(driver, "TC056_PriceMismatch_" + System.currentTimeMillis());
                test.fail("❌ Price mismatch.")
                    .addScreenCaptureFromPath(path);
                Assert.fail("Price calculation incorrect");
            }

            // 12. Click Finish
            driver.findElement(By.id("finish")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlContains("checkout-complete.html"));
            test.pass("✅ Clicked Finish and navigated to confirmation page.");

            // 13. Verify confirmation message
            String confirmationMsg = driver.findElement(By.className("complete-header")).getText();
            if (confirmationMsg.equalsIgnoreCase("THANK YOU FOR YOUR ORDER!")) {
                test.pass("✅ Confirmation message displayed: " + confirmationMsg);
            } else {
                String path = Screenshot.Capture(driver, "TC056_ConfirmationFail_" + System.currentTimeMillis());
                test.fail("❌ Confirmation message mismatch. Found: " + confirmationMsg)
                    .addScreenCaptureFromPath(path);
                Assert.fail("Confirmation message mismatch");
            }

            // Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));
            test.pass("✅ Logout successful after order confirmation.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC056_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
    
 //--------------------------------------------------------------------------------------------------
 //7.Locked Out User Login Attempt

    
    @Test(dataProvider = "lockedOutData")
    public void TC057_lockedOutUserLoginAttempt(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC057 - Locked Out User Login Attempt");

        try {
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            WebElement errorMsg = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("h3[data-test='error']")));

            String expectedPartialMsg = "Sorry, this user has been locked out.";
            if (errorMsg.getText().trim().contains(expectedPartialMsg)) {
                test.pass("✅ Correct error displayed for locked_out_user: " + errorMsg.getText());
            } else {
                String path = Screenshot.Capture(driver, "TC057_ErrorMismatch_" + System.currentTimeMillis());
                test.fail("❌ Incorrect error message: " + errorMsg.getText())
                    .addScreenCaptureFromPath(path);
                Assert.fail("Error message mismatch");
            }

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC057_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }

 //---------------------------------------------------------------------------------
//8.Performance Glitch User Access

    @Test(dataProvider = "performanceGlitchData")
    public void TC058_performanceGlitchUserAccess(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC058 - Performance Glitch User Access");

        try {
            // Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();

            // Wait for inventory page
            new WebDriverWait(driver, Duration.ofSeconds(20)) // allow slower load
                .until(ExpectedConditions.urlContains("inventory.html"));

            test.pass("✅ Performance Glitch User logged in successfully: " + username);

            // Open menu and logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));

            test.pass("✅ Logout successful for Performance Glitch User.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC058_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
//-------------------------------------------------------------------------
//9. Problem User Cart Behavior
    @Test(dataProvider = "problemUserData")
    public void TC059_problemUserCartBehavior(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC059 - Problem User Cart Behavior");

        try {
            // 1-5. Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully as: " + username);

            // 6. Add item to cart
            driver.findElement(By.xpath("(//button[contains(@id,'add-to-cart')])[1]")).click();
            test.pass("✅ Item added to cart.");

            // 7. Navigate to cart page
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated to cart page.");

            // 8. Verify item in cart (handle possible UI glitch)
            try {
                WebElement itemImg = driver.findElement(By.xpath("//div[@class='cart_item']//img"));
                test.pass("✅ Item image displayed correctly.");
            } catch (org.openqa.selenium.NoSuchElementException e) {
                test.warning("⚠️ UI glitch: Item image not displayed for problem_user (expected).");
            }

            WebElement itemName = driver.findElement(By.className("inventory_item_name"));
            if (itemName.isDisplayed()) {
                test.pass("✅ Item name displayed in cart: " + itemName.getText());
            } else {
                test.fail("❌ Item not displayed in cart.");
                Assert.fail("Item not displayed in cart");
            }

            // 9-10. Open menu and Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));
            test.pass("✅ Logout successful.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC059_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
    
//----------------------------------------------------------------------------------------------------

 //10. Logout After Checkout
    @Test(dataProvider = "logindata")
    public void TC060_logoutAfterCheckout(String username, String password, String firstName, String lastName, String postalCode) throws IOException {
        test = extent.createTest("TC060 - Logout After Checkout");

        try {
            // 1-5. Login
            Login_PageFactory login = new Login_PageFactory(driver);
            login.enterUsername(username);
            login.enterPassword(password);
            login.clickLogin();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("inventory.html"));
            test.pass("✅ Logged in successfully as: " + username);

            // 6. Add item to cart
            driver.findElement(By.id("add-to-cart-sauce-labs-backpack")).click();
            test.pass("✅ Added Backpack to cart.");

            // 7. Navigate to cart page
            driver.findElement(By.className("shopping_cart_link")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("cart.html"));
            test.pass("✅ Navigated to cart page.");

            // 8. Click Checkout
            driver.findElement(By.id("checkout")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("checkout-step-one.html"));
            test.pass("✅ Clicked Checkout.");

            // 9. Enter data from Excel
            driver.findElement(By.id("first-name")).sendKeys(firstName);
            driver.findElement(By.id("last-name")).sendKeys(lastName);
            driver.findElement(By.id("postal-code")).sendKeys(postalCode);
            test.pass("✅ Entered user information for checkout.");

            // 10. Click Continue
            driver.findElement(By.id("continue")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("checkout-step-two.html"));
            test.pass("✅ Proceeded to checkout summary page.");

            // 11. Click Finish
            driver.findElement(By.id("finish")).click();
            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlContains("checkout-complete.html"));
            test.pass("✅ Finished checkout, confirmation page displayed.");

            // 12. Verify confirmation message
            String confirmationMsg = driver.findElement(By.className("complete-header")).getText();
            if (confirmationMsg.equalsIgnoreCase("THANK YOU FOR YOUR ORDER!")) {
                test.pass("✅ Confirmation message displayed: " + confirmationMsg);
            } else {
                String path = Screenshot.Capture(driver, "TC060_ConfirmationFail_" + System.currentTimeMillis());
                test.fail("❌ Confirmation message mismatch. Found: " + confirmationMsg)
                    .addScreenCaptureFromPath(path);
                Assert.fail("Confirmation message mismatch");
            }

            // 13-14. Open menu and Logout
            driver.findElement(By.id("react-burger-menu-btn")).click();
            new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.elementToBeClickable(By.id("logout_sidebar_link")));
            driver.findElement(By.id("logout_sidebar_link")).click();

            new WebDriverWait(driver, Duration.ofSeconds(10))
                    .until(ExpectedConditions.urlToBe("https://www.saucedemo.com/"));
            test.pass("✅ Logout successful from confirmation page. Redirected to login page.");

        } catch (Exception e) {
            String path = Screenshot.Capture(driver, "TC060_Exception_" + System.currentTimeMillis());
            test.fail("❌ Exception occurred: " + e.getMessage())
                .addScreenCaptureFromPath(path);
            Assert.fail(e.getMessage());
        }
    }
    
    
    
    
    
    
    @DataProvider
    public Object[][] logindata() throws IOException {
        String excelPath = projectPath + "\\src\\test\\resources\\Testdata\\testdata.xlsx";
        return ExcelUtiles.getData(excelPath, "Sheet1");
    }
    @DataProvider(name = "lockedOutData")
    public Object[][] lockedOutData() throws IOException {
        String excelPath = projectPath + "\\src\\test\\resources\\Testdata\\testdata.xlsx";
        return ExcelUtiles.getData(excelPath, "Sheet2"); // <-- Sheet2 has locked_out_user
    }
    @DataProvider(name = "performanceGlitchData")
    public Object[][] performanceGlitchData() throws IOException {
        String excelPath = projectPath + "\\src\\test\\resources\\Testdata\\testdata.xlsx";
        return ExcelUtiles.getData(excelPath, "Sheet3"); // <-- Sheet3 has performance_glitch_user
    }
    @DataProvider
    public Object[][] problemUserData() throws IOException {
        String excelPath = projectPath + "\\src\\test\\resources\\Testdata\\testdata.xlsx";
        return ExcelUtiles.getData(excelPath, "Sheet4");
    }


}
