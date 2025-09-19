package com.saucedemo.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.*;

public class Login_PageFactory {
    WebDriver driver;

    @FindBy(id = "user-name")
    WebElement uname;

    @FindBy(id = "password")
    WebElement pword;

    @FindBy(id = "login-button")
    WebElement loginbutton;

    public Login_PageFactory(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public void enterUsername(String username) {
        uname.clear();
        uname.sendKeys(username);
    }

    public void enterPassword(String password) {
        pword.clear();
        pword.sendKeys(password);
    }

    public void clickLogin() {
        loginbutton.click();
    }
}
