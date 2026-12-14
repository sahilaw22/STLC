package com.revision.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

/** Page Object using PageFactory: @FindBy fields are located lazily when first used. */
public class SecureAreaPage {

    private final WebDriver driver;

    @FindBy(css = "h2")
    private WebElement heading;

    @FindBy(css = "a[href='/logout']")
    private WebElement logoutLink;

    @FindBy(id = "flash")
    private WebElement flash;

    public SecureAreaPage(WebDriver driver) {
        this.driver = driver;
        PageFactory.initElements(driver, this);
    }

    public String heading() {
        return heading.getText();
    }

    public String flashMessage() {
        return flash.getText();
    }

    public LoginPage logout() {
        logoutLink.click();
        return new LoginPage(driver);
    }
}
