package com.revision.added;

import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.revision.base.BaseTest;
import com.revision.utils.Sites;

/** ADDED TOPIC 11 - Web tables: rows, columns, cell by position, find row by text, sum a column, sorting. */
public class A11_WebTablesTest extends BaseTest {

    private static final By ROWS = By.cssSelector("#table1 tbody tr");

    @Test(groups = {"added", "internet"})
    public void rowsAndColumns() {
        driver.get(Sites.THE_INTERNET + "/tables");
        List<WebElement> headers = driver.findElements(By.cssSelector("#table1 thead th"));
        List<WebElement> rows = driver.findElements(ROWS);

        Assert.assertEquals(headers.size(), 6);
        Assert.assertTrue(rows.size() >= 1);
        Assert.assertEquals(headers.get(0).getText(), "Last Name");

        // cell by position: row 1, column 2 (XPath is 1-based)
        String firstName = driver.findElement(By.xpath("//table[@id='table1']//tbody/tr[1]/td[2]")).getText();
        System.out.println("Row 1 first name: " + firstName);
        Assert.assertFalse(firstName.isEmpty());
    }

    @Test(groups = {"added", "internet"})
    public void findRowByTextAndSumColumn() {
        driver.get(Sites.THE_INTERNET + "/tables");

        // find the email for a given last name
        String lastName = driver.findElement(By.xpath("//table[@id='table1']//tbody/tr[1]/td[1]")).getText();
        String email = driver.findElement(
                By.xpath("//table[@id='table1']//td[text()='" + lastName + "']/following-sibling::td[2]")).getText();
        Assert.assertTrue(email.contains("@"));

        // sum the "Due" column (4th) -> "$50.00" -> 50.00
        double total = 0;
        for (WebElement due : driver.findElements(By.cssSelector("#table1 tbody tr td:nth-of-type(4)"))) {
            total += Double.parseDouble(due.getText().replace("$", "").replace(",", ""));
        }
        System.out.println("Total due: " + total);
        Assert.assertTrue(total > 0);
    }

    @Test(groups = {"added", "internet"})
    public void sortingByColumn() {
        driver.get(Sites.THE_INTERNET + "/tables");
        driver.findElement(By.cssSelector("#table1 thead th:nth-of-type(4)")).click();   // click the "Due" header

        List<Double> values = new ArrayList<>();
        for (WebElement due : driver.findElements(By.cssSelector("#table1 tbody tr td:nth-of-type(4)"))) {
            values.add(Double.parseDouble(due.getText().replace("$", "").replace(",", "")));
        }
        List<Double> sorted = new ArrayList<>(values);
        sorted.sort(Double::compare);
        Assert.assertEquals(values, sorted, "Due column should be ascending after one click");
    }
}
