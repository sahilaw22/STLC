package com.revision.added;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;
import com.revision.utils.TestPages;

/** ADDED TOPIC 4 - Checkboxes, radio buttons and <select> state handling. */
public class A04_CheckboxRadioSelectTest extends BaseTest {

    @Test(groups = {"added", "offline"})
    public void checkboxToggle() {
        driver.get(TestPages.FORM);
        WebElement agree = driver.findElement(By.id("agree"));      // starts checked
        Assert.assertTrue(agree.isSelected());
        agree.click();
        Assert.assertFalse(agree.isSelected());

        // Safe pattern: only click when the state is wrong
        if (!agree.isSelected()) agree.click();
        Assert.assertTrue(agree.isSelected());
    }

    @Test(groups = {"added", "offline"})
    public void radioButtons() {
        driver.get(TestPages.FORM);
        WebElement male = driver.findElement(By.id("male"));
        WebElement female = driver.findElement(By.id("female"));

        male.click();
        Assert.assertTrue(male.isSelected());
        female.click();
        Assert.assertTrue(female.isSelected());
        Assert.assertFalse(male.isSelected(), "radio group allows only one selected");
    }

    @Test(groups = {"added", "offline"})
    public void selectStateChecks() {
        driver.get(TestPages.FORM);
        Select country = new Select(driver.findElement(By.id("country")));
        Assert.assertFalse(country.isMultiple());
        Assert.assertEquals(country.getOptions().size(), 3);
        Assert.assertEquals(country.getFirstSelectedOption().getText(), "India");

        country.selectByVisibleText("USA");
        Assert.assertEquals(country.getFirstSelectedOption().getAttribute("value"), "us");
        country.selectByValue("uk");
        Assert.assertEquals(country.getFirstSelectedOption().getText(), "UK");
        country.selectByIndex(0);
        Assert.assertEquals(country.getFirstSelectedOption().getText(), "India");
    }

    /** Select every checkbox on a page - typical loop. */
    @Test(groups = {"added", "internet"})
    public void selectAllCheckboxes() {
        driver.get(Sites.THE_INTERNET + "/checkboxes");
        List<WebElement> boxes = driver.findElements(By.cssSelector("input[type='checkbox']"));
        for (WebElement box : boxes) {
            if (!box.isSelected()) box.click();
        }
        for (WebElement box : boxes) {
            Assert.assertTrue(box.isSelected());
        }
    }
}
