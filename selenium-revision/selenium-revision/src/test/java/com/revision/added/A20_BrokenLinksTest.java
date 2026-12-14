package com.revision.added;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/**
 * ADDED TOPIC 20 - Broken link check: collect every <a href>, send an HTTP request, report status >= 400.
 * Selenium finds the links; Java's HttpClient checks them (Selenium cannot read HTTP status codes).
 */
public class A20_BrokenLinksTest extends BaseTest {

    @Test(groups = {"added", "internet"})
    public void findBrokenLinks() throws Exception {
        driver.get(Sites.THE_INTERNET + "/status_codes");
        List<WebElement> links = driver.findElements(By.cssSelector("div.example a[href^='status_codes/']"));
        Assert.assertFalse(links.isEmpty());

        HttpClient client = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        Map<String, Integer> broken = new LinkedHashMap<>();
        for (WebElement link : links) {
            String url = link.getAttribute("href");                 // getAttribute("href") returns the absolute URL
            HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().timeout(Duration.ofSeconds(15)).build();
            int status = client.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            System.out.println(status + "  " + url);
            if (status >= 400) broken.put(url, status);
        }

        System.out.println("Broken links: " + broken);
        Assert.assertTrue(broken.values().contains(404), "page links to a 404");
        Assert.assertTrue(broken.values().contains(500), "page links to a 500");
    }
}
