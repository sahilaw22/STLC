package com.revision.added;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.TestPages;

/**
 * ADDED TOPIC 8 - JavascriptExecutor: run JS in the page when WebDriver commands are not enough.
 * executeScript(script, args...) -> arguments[0], arguments[1] ... ; "return ..." gives a Java value back.
 */
public class A08_JavaScriptExecutorTest extends BaseTest {

    private JavascriptExecutor js() {
        return (JavascriptExecutor) driver;
    }

    @Test(groups = {"added", "offline"})
    public void readValuesFromThePage() {
        driver.get(TestPages.JS);
        Assert.assertEquals(js().executeScript("return document.title;"), "JS Practice");
        Assert.assertEquals(js().executeScript("return document.readyState;"), "complete");

        Object list = js().executeScript("return [1, 2, 3];");          // JS array -> java.util.List<Long>
        Assert.assertEquals(((List<?>) list).size(), 3);

        String text = (String) js().executeScript("return arguments[0].innerText;", driver.findElement(By.id("top")));
        Assert.assertEquals(text, "Top of page");
    }

    @Test(groups = {"added", "offline"})
    public void scrolling() {
        driver.get(TestPages.JS);
        WebElement bottom = driver.findElement(By.id("bottom"));

        js().executeScript("arguments[0].scrollIntoView(true);", bottom);          // scroll to element
        Assert.assertTrue(((Number) js().executeScript("return window.pageYOffset;")).longValue() > 0);

        js().executeScript("window.scrollTo(0, 0);");                              // top
        Assert.assertEquals(((Number) js().executeScript("return window.pageYOffset;")).longValue(), 0L);

        js().executeScript("window.scrollTo(0, document.body.scrollHeight);");     // bottom
        js().executeScript("window.scrollBy(0, -200);");                           // relative scroll
    }

    /** A native click fails when another element covers the target; a JS click ignores overlays. */
    @Test(groups = {"added", "offline"})
    public void jsClickWhenOverlayBlocksNativeClick() {
        driver.get(TestPages.JS);
        WebElement covered = driver.findElement(By.id("covered"));

        Assert.assertThrows(ElementClickInterceptedException.class, covered::click);

        js().executeScript("arguments[0].click();", covered);
        Assert.assertEquals(driver.findElement(By.id("res")).getText(), "clicked");
    }

    @Test(groups = {"added", "offline"})
    public void setValueAndHighlight() {
        driver.get(TestPages.JS);
        WebElement input = driver.findElement(By.id("inp"));

        js().executeScript("arguments[0].value = arguments[1];", input, "set by JS");
        Assert.assertEquals(input.getDomProperty("value"), "set by JS");

        js().executeScript("arguments[0].style.border = '3px solid red';", input);  // handy while debugging
        Assert.assertTrue(input.getDomAttribute("style").contains("border"));
    }

    @Test(groups = {"added", "offline"})
    public void asyncScript() {
        driver.get(TestPages.JS);
        driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(5));
        Object result = js().executeAsyncScript(
                "var done = arguments[arguments.length - 1];" +    // last argument = callback
                "setTimeout(function(){ done('finished'); }, 500);");
        Assert.assertEquals(result, "finished");
    }
}
