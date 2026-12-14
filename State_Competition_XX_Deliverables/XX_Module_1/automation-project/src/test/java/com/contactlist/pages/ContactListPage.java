package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

/**
 * Page object for the authenticated Contact List table view ({@code /contactList}).
 */
public class ContactListPage extends BasePage {

    private static final By LOGOUT_BUTTON = By.id("logout");
    private static final By ADD_CONTACT_BUTTON = By.id("add-contact");
    private static final By CONTACT_TABLE = By.cssSelector("table.contactTable");
    private static final By CONTACT_ROWS = By.cssSelector("tr.contactTableBodyRow");

    public ContactListPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits for navigation to {@code /contactList} and completion of the async {@code GET /contacts} table render.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/contactList");
        waitUtils.waitForVisible(ADD_CONTACT_BUTTON);
        // contactList.js appends table.contactTable once GET /contacts resolves even when 0 rows exist.
        waitUtils.waitForVisible(CONTACT_TABLE);
    }

    /**
     * Opens the Add Contact form.
     *
     * @return initialized {@link AddContactPage}
     */
    public AddContactPage clickAddContact() {
        elementUtils.click(ADD_CONTACT_BUTTON);
        AddContactPage addContactPage = new AddContactPage(driver);
        addContactPage.waitUntilLoaded();
        return addContactPage;
    }

    /**
     * Clicks Logout and waits for redirection back to the login page.
     *
     * @return {@link LoginPage}
     */
    public LoginPage clickLogout() {
        elementUtils.click(LOGOUT_BUTTON);
        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitUntilLoaded();
        return loginPage;
    }

    /**
     * Dynamically searches the rendered contact table for a row matching the given full name and email.
     *
     * @param fullName expected {@code firstName + " " + lastName}
     * @param email    expected contact email
     * @return {@code true} if a matching row is present
     */
    public boolean isContactPresent(String fullName, String email) {
        waitUntilLoaded();
        List<WebElement> rows = elementUtils.findElements(CONTACT_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 4) {
                String rowName = cells.get(1).getText().trim();
                String rowEmail = cells.get(3).getText().trim();
                if (rowName.equals(fullName) && (email == null || email.isBlank() || rowEmail.equalsIgnoreCase(email))) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Opens the Contact Details view by dynamically locating and clicking the matching row.
     *
     * @param fullName expected {@code firstName + " " + lastName}
     * @param email    expected contact email
     * @return initialized {@link ContactDetailsPage}
     */
    public ContactDetailsPage openContactDetails(String fullName, String email) {
        waitUntilLoaded();
        List<WebElement> rows = elementUtils.findElements(CONTACT_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 4) {
                String rowName = cells.get(1).getText().trim();
                String rowEmail = cells.get(3).getText().trim();
                if (rowName.equals(fullName) && (email == null || email.isBlank() || rowEmail.equalsIgnoreCase(email))) {
                    row.click();
                    ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
                    detailsPage.waitUntilLoaded();
                    return detailsPage;
                }
            }
        }
        throw new IllegalStateException("Contact row not found for name='" + fullName + "', email='" + email + "'");
    }
}
