package com.contactlist.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for viewing a single contact's details ({@code /contactDetails}).
 * The live page renders an empty {@code <title>}, so verification relies on {@code <h1>} and span fields.
 */
public class ContactDetailsPage extends BasePage {

    private static final By EDIT_CONTACT_BUTTON = By.id("edit-contact");
    private static final By DELETE_BUTTON = By.id("delete");
    private static final By RETURN_BUTTON = By.id("return");
    private static final By FIRST_NAME_SPAN = By.id("firstName");
    private static final By LAST_NAME_SPAN = By.id("lastName");
    private static final By BIRTHDATE_SPAN = By.id("birthdate");
    private static final By EMAIL_SPAN = By.id("email");
    private static final By PHONE_SPAN = By.id("phone");
    private static final By STREET1_SPAN = By.id("street1");
    private static final By STREET2_SPAN = By.id("street2");
    private static final By CITY_SPAN = By.id("city");
    private static final By STATE_PROVINCE_SPAN = By.id("stateProvince");
    private static final By POSTAL_CODE_SPAN = By.id("postalCode");
    private static final By COUNTRY_SPAN = By.id("country");

    public ContactDetailsPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until {@code /contactDetails} loads and async {@code GET /contacts/:id} populates the name span.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/contactDetails");
        waitUtils.waitForVisible(EDIT_CONTACT_BUTTON);
        waitUtils.waitForNonEmptyText(FIRST_NAME_SPAN);
    }

    /**
     * Navigates to the Edit Contact page.
     *
     * @return initialized {@link EditContactPage}
     */
    public EditContactPage clickEditContact() {
        elementUtils.click(EDIT_CONTACT_BUTTON);
        EditContactPage editPage = new EditContactPage(driver);
        editPage.waitUntilLoaded();
        return editPage;
    }

    /**
     * Clicks Delete Contact, accepts the confirmation alert, and waits for redirection to {@code /contactList}.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage deleteAndConfirm() {
        elementUtils.click(DELETE_BUTTON);
        elementUtils.acceptAlert();
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    /**
     * Returns to the contact list without modifying the contact.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage clickReturnToList() {
        elementUtils.click(RETURN_BUTTON);
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    public String getFirstName() {
        return elementUtils.getText(FIRST_NAME_SPAN);
    }

    public String getLastName() {
        return elementUtils.getText(LAST_NAME_SPAN);
    }

    public String getBirthdate() {
        return elementUtils.getText(BIRTHDATE_SPAN);
    }

    public String getEmail() {
        return elementUtils.getText(EMAIL_SPAN);
    }

    public String getPhone() {
        return elementUtils.getText(PHONE_SPAN);
    }

    public String getStreet1() {
        return elementUtils.getText(STREET1_SPAN);
    }

    public String getStreet2() {
        return elementUtils.getText(STREET2_SPAN);
    }

    public String getCity() {
        return elementUtils.getText(CITY_SPAN);
    }

    public String getStateProvince() {
        return elementUtils.getText(STATE_PROVINCE_SPAN);
    }

    public String getPostalCode() {
        return elementUtils.getText(POSTAL_CODE_SPAN);
    }

    public String getCountry() {
        return elementUtils.getText(COUNTRY_SPAN);
    }
}
