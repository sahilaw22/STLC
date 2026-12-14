package com.revision.video;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 5 - Dropdowns with the Select class (single + multi select).
 * Select works ONLY on <select> tags. Custom (div/ul based) dropdowns need normal click().
 */
public class T05_DropdownTest extends BaseTest {

    /** Same steps as the video (LambdaTest playground). */
    @Test(groups = {"video", "internet"})
    public void singleAndMultiSelectFromVideo() {
        driver.get(Sites.LAMBDATEST_PLAYGROUND + "/select-dropdown-demo");

        WebElement dayDropdown = driver.findElement(By.id("select-demo"));
        Select sel = new Select(dayDropdown);
        sel.selectByVisibleText("Friday");
        WebElement firstSelectedOption = sel.getFirstSelectedOption();
        System.out.println("Select dropdown value: " + firstSelectedOption.getText());
        Assert.assertEquals(firstSelectedOption.getText(), "Friday");

        sel.selectByIndex(0);          // by position (0-based)
        sel.selectByValue("Sunday");   // by the value="" attribute

        // multiple dropdown
        WebElement multiDropdown = driver.findElement(By.id("multi-select"));
        Select countries = new Select(multiDropdown);
        Assert.assertTrue(countries.isMultiple());
        countries.selectByIndex(2);
        countries.selectByValue("Texas");
        List<WebElement> allSelectedOptions = countries.getAllSelectedOptions();
        for (WebElement country : allSelectedOptions) {
            System.out.println("selected: " + country.getText());
        }
        Assert.assertEquals(allSelectedOptions.size(), 2);
        countries.deselectAll();       // only allowed on multi-selects
    }

    /** Stable equivalent on the-internet. */
    @Test(groups = {"internet"})
    public void selectOnTheInternet() {
        driver.get(Sites.THE_INTERNET + "/dropdown");
        Select select = new Select(driver.findElement(By.id("dropdown")));
        select.selectByVisibleText("Option 2");
        Assert.assertEquals(select.getFirstSelectedOption().getText(), "Option 2");
        Assert.assertEquals(select.getOptions().size(), 3); // placeholder + 2 options
    }
}
