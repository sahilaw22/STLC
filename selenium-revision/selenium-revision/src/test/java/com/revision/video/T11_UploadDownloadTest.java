package com.revision.video;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.base.DriverFactory;
import com.revision.utils.FileUtil;
import com.revision.utils.Sites;

/**
 * VIDEO TOPIC 11 - File upload and file download.
 *
 * UPLOAD: never click the "Choose file" button (it opens an OS dialog Selenium can't drive).
 *         sendKeys(absolutePathOfFile) straight into <input type="file">.
 *         On a remote grid/cloud, driver.setFileDetector(new LocalFileDetector()) so the file is
 *         transferred first (DriverFactory already does it for remote drivers).
 *
 * DOWNLOAD: set the browser prefs (DriverFactory does it):
 *         download.default_directory + download.prompt_for_download=false
 *         then WAIT for the file - the video used Thread.sleep(10000); polling is faster and safer.
 */
public class T11_UploadDownloadTest extends BaseTest {

    private static final Path LOGO = Path.of("test-data", "logo.png").toAbsolutePath();

    /** Video example (blueimp jQuery File Upload demo). */
    @Test(groups = {"video", "internet"})
    public void uploadOnBlueimpDemo() {
        driver.get("https://blueimp.github.io/jQuery-File-Upload/");
        driver.findElement(By.xpath("//input[@type='file']")).sendKeys(new File("./test-data/logo.png").getAbsolutePath());
        driver.findElement(By.xpath("//span[.='Start upload']")).click();

        boolean displayed = new WebDriverWait(driver, Duration.ofSeconds(15))
                .until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("button.delete")))
                .isDisplayed();
        Assert.assertTrue(displayed);
    }

    /** Stable upload with assertion. */
    @Test(groups = {"internet"})
    public void uploadOnTheInternet() {
        driver.get(Sites.THE_INTERNET + "/upload");
        driver.findElement(By.id("file-upload")).sendKeys(LOGO.toString());
        driver.findElement(By.id("file-submit")).click();
        Assert.assertEquals(driver.findElement(By.tagName("h3")).getText(), "File Uploaded!");
        Assert.assertEquals(driver.findElement(By.id("uploaded-files")).getText().trim(), "logo.png");
    }

    @Test(groups = {"internet"})
    public void downloadFile() throws Exception {
        if (!"local".equalsIgnoreCase(System.getProperty("execution", "local"))) {
            throw new SkipException("Download folder check only works for local execution");
        }
        Path dir = DriverFactory.DOWNLOAD_DIR;
        FileUtil.cleanDir(dir);

        driver.get(Sites.THE_INTERNET + "/download");
        driver.findElement(By.cssSelector("div.example a[href^='download/']")).click(); // first file in the list

        Path file = FileUtil.waitForDownload(dir, Duration.ofSeconds(30));
        System.out.println("Downloaded: " + file);
        Assert.assertTrue(Files.size(file) > 0);
    }
}
