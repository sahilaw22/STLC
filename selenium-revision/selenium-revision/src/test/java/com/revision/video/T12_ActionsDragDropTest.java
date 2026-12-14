package com.revision.video;

import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 12 - Advanced User Interactions (Actions class).
 * The video covers: moveToElement (hover), dragAndDrop, dragAndDropBy (offset) and the
 * getLocation() variant, then stops at "// other methods" (see A06_ActionsClassTest for the rest).
 *
 * Always finish an Actions chain with .perform() (build() is optional; perform() calls it).
 */
public class T12_ActionsDragDropTest extends BaseTest {

    /** Hover (moveToElement). Video used LambdaTest's "Developers" menu; the-internet has a stable hover page. */
    @Test(groups = {"video", "internet"})
    public void moveToElement() {
        driver.get(Sites.THE_INTERNET + "/hovers");
        WebElement firstFigure = driver.findElement(By.cssSelector(".figure"));
        WebElement caption = firstFigure.findElement(By.cssSelector(".figcaption"));
        Assert.assertFalse(caption.isDisplayed(), "caption hidden before hover");

        Actions builder = new Actions(driver);
        builder.moveToElement(firstFigure).perform();

        Assert.assertTrue(caption.isDisplayed(), "caption visible after hover");
        Assert.assertEquals(caption.findElement(By.tagName("h5")).getText(), "name: user1");
    }

    /** Video: drag and drop between two elements (letcode.in/dropable). */
    @Test(groups = {"video", "internet"})
    public void dragDrop() {
        driver.get(Sites.LETCODE + "/dropable");
        WebElement sourceEle = driver.findElement(By.id("draggable"));
        WebElement targetEle = driver.findElement(By.id("droppable"));
        Actions builder = new Actions(driver);
        builder.dragAndDrop(sourceEle, targetEle).perform();
        System.out.println("Target text after drop: " + targetEle.getText());
    }

    /** Stable drag-and-drop with an assertion (jQuery UI droppable lives inside an iframe). */
    @Test(groups = {"internet"})
    public void dragDropWithAssertion() {
        driver.get(Sites.JQUERY_UI + "/droppable/");
        driver.switchTo().frame(driver.findElement(By.cssSelector("iframe.demo-frame")));
        WebElement source = driver.findElement(By.id("draggable"));
        WebElement target = driver.findElement(By.id("droppable"));
        new Actions(driver).dragAndDrop(source, target).perform();
        Assert.assertEquals(target.getText(), "Dropped!");
    }

    /** Video: dragAndDropBy(element, xOffset, yOffset) - move by pixels. */
    @Test(groups = {"video", "internet"})
    public void dragDropByOffset() {
        driver.get(Sites.JQUERY_UI + "/draggable/");
        driver.switchTo().frame(0);                                  // video: frame(0)
        WebElement source = driver.findElement(By.id("draggable"));
        Point before = source.getLocation();

        new Actions(driver).dragAndDropBy(source, 50, 20).perform();

        Point after = source.getLocation();
        Assert.assertTrue(after.getX() > before.getX() && after.getY() > before.getY(),
                "moved from " + before + " to " + after);
    }

    /** Video: offset calculated from the element's current getLocation(). */
    @Test(groups = {"video", "internet"})
    public void dragDropByLocation() {
        driver.get(Sites.JQUERY_UI + "/draggable/");
        driver.switchTo().frame(0);
        Actions builder = new Actions(driver);
        WebElement sourceEle = driver.findElement(By.id("draggable"));
        Point location = sourceEle.getLocation();
        int x = location.getX();
        int y = location.getY();
        builder.dragAndDropBy(sourceEle, x + 30, y + 20).perform();
        Assert.assertNotEquals(sourceEle.getLocation(), location);
    }
}
