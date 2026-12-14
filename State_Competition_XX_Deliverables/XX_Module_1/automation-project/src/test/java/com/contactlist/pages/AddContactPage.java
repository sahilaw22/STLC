package com.contactlist.pages;

import com.contactlist.models.ContactData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for adding a new contact ({@code /addContact}).
 */
public class AddContactPage extends BasePage {

    private static final By FIRST_NAME_INPUT = By.id("firstName");
    private static final By LAST_NAME_INPUT = By.id("lastName");
    private static final By BIRTHDATE_INPUT = By.id("birthdate");
    private static final By EMAIL_INPUT = By.id("email");
    private static final By PHONE_INPUT = By.id("phone");
    private static final By STREET1_INPUT = By.id("street1");
    private static final By STREET2_INPUT = By.id("street2");
    private static final By CITY_INPUT = By.id("city");
    private static final By STATE_PROVINCE_INPUT = By.id("stateProvince");
    private static final By POSTAL_CODE_INPUT = By.id("postalCode");
    private static final By COUNTRY_INPUT = By.id("country");
    private static final By SUBMIT_BUTTON = By.id("submit");
    private static final By CANCEL_BUTTON = By.id("cancel");
    private static final By ERROR_BANNER = By.id("error");

    public AddContactPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until the Add Contact form is visible.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/addContact");
        waitUtils.waitForVisible(FIRST_NAME_INPUT);
    }

    /**
     * Fills all contact fields from {@link ContactData} and submits the form.
     *
     * @param contact parameterized contact payload
     */
    public void fillAndSubmit(ContactData contact) {
        populateForm(contact);
        elementUtils.click(SUBMIT_BUTTON);
    }

    /**
     * Populates form fields without submitting, allowing validation tests to override individual values.
     *
     * @param contact contact data model
     */
    public void populateForm(ContactData contact) {
        elementUtils.type(FIRST_NAME_INPUT, contact.getFirstName());
        elementUtils.type(LAST_NAME_INPUT, contact.getLastName());
        elementUtils.type(BIRTHDATE_INPUT, contact.getBirthdate());
        elementUtils.type(EMAIL_INPUT, contact.getEmail());
        elementUtils.type(PHONE_INPUT, contact.getPhone());
        elementUtils.type(STREET1_INPUT, contact.getStreet1());
        elementUtils.type(STREET2_INPUT, contact.getStreet2());
        elementUtils.type(CITY_INPUT, contact.getCity());
        elementUtils.type(STATE_PROVINCE_INPUT, contact.getStateProvince());
        elementUtils.type(POSTAL_CODE_INPUT, contact.getPostalCode());
        elementUtils.type(COUNTRY_INPUT, contact.getCountry());
    }

    /**
     * Cancels contact creation and navigates back to the contact list.
     *
     * @return {@link ContactListPage}
     */
    public ContactListPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        ContactListPage listPage = new ContactListPage(driver);
        listPage.waitUntilLoaded();
        return listPage;
    }

    /**
     * Waits for and returns the form validation error text.
     *
     * @return trimmed validation error
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
