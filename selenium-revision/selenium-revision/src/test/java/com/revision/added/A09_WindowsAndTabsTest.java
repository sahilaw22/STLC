package com.revision.added;

import java.time.Duration;
import java.util.Set;

import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/** ADDED TOPIC 9 - Selenium 4 new window/tab API, switching by title, waiting for a new window. */
public class A09_WindowsAndTabsTest extends BaseTest {

    @Test(groups = {"added", "internet"})
    public void openNewTabAndSwitchBack() {
        driver.get(Sites.THE_INTERNET + "/");
        String original = driver.getWindowHandle();

        driver.switchTo().newWindow(WindowType.TAB);          // opens AND switches (use WindowType.WINDOW for a window)
        driver.get(Sites.THE_INTERNET + "/login");
        Assert.assertEquals(driver.getWindowHandles().size(), 2);
        Assert.assertTrue(driver.getCurrentUrl().endsWith("/login"));

        driver.close();                                       // close the new tab
        driver.switchTo().window(original);                   // always switch back
        Assert.assertFalse(driver.getCurrentUrl().endsWith("/login"));
    }

    @Test(groups = {"added", "internet"})
    public void waitForNewWindowAndSwitchByTitle() {
        driver.get(Sites.THE_INTERNET + "/windows");
        String parent = driver.getWindowHandle();

        driver.findElement(By.linkText("Click Here")).click();
        new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));

        switchToWindowWithTitle("New Window");
        Assert.assertEquals(driver.findElement(By.tagName("h3")).getText(), "New Window");

        driver.close();
        driver.switchTo().window(parent);
    }

    /** Reusable helper: iterate handles until the title matches. */
    private void switchToWindowWithTitle(String title) {
        Set<String> handles = driver.getWindowHandles();
        for (String handle : handles) {
            driver.switchTo().window(handle);
            if (driver.getTitle().equals(title)) return;
        }
        Assert.fail("No window titled " + title);
    }
}
