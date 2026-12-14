package com.revision.video;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 7 - Multiple windows/tabs.
 * getWindowHandle() = current window id, getWindowHandles() = all ids (a Set - no order guarantee!),
 * switchTo().window(id), close() = current window only, quit() = everything.
 */
public class T07_WindowHandlingTest extends BaseTest {

    /** Same flow as the video: click a link that opens a child window. */
    @Test(groups = {"video", "internet"})
    public void windowsFromVideo() {
        driver.get(Sites.LAMBDATEST_PLAYGROUND + "/window-popup-modal-demo");
        System.out.println("Parent window: " + driver.getTitle());
        String parentWindow = driver.getWindowHandle();
        System.out.println(parentWindow);

        // video used By.linkText("Follow On Twitter"); partial text survives the Twitter -> X rename
        driver.findElement(By.partialLinkText("Follow On")).click();

        Set<String> windowHandles = driver.getWindowHandles();
        List<String> windows = new ArrayList<>(windowHandles);
        driver.switchTo().window(windows.get(1));
        String title = driver.getTitle();
        System.out.println("Child window: " + title);
        driver.close();                                   // close child

        driver.switchTo().window(parentWindow);           // MUST switch back after closing
        System.out.println("Back to parent: " + driver.getTitle());
    }

    /** Stable equivalent with assertions. */
    @Test(groups = {"internet"})
    public void childWindowOnTheInternet() {
        driver.get(Sites.THE_INTERNET + "/windows");
        String parent = driver.getWindowHandle();
        driver.findElement(By.linkText("Click Here")).click();

        List<String> windows = new ArrayList<>(driver.getWindowHandles());
        Assert.assertEquals(windows.size(), 2);
        // do not trust list order: pick the handle that is NOT the parent
        String child = windows.stream().filter(h -> !h.equals(parent)).findFirst().orElseThrow();
        driver.switchTo().window(child);
        Assert.assertEquals(driver.findElement(By.tagName("h3")).getText(), "New Window");
        driver.close();
        driver.switchTo().window(parent);
        Assert.assertEquals(driver.findElement(By.tagName("h3")).getText(), "Opening a new window");
    }
}
