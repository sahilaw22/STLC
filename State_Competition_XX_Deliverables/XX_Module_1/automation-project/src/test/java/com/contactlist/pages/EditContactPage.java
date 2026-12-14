package com.contactlist.pages;

import com.contactlist.models.ContactData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for editing an existing contact ({@code /editContact}).
 */
public class EditContactPage extends BasePage {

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

    public EditContactPage(WebDriver driver) {
        super(driver);
    }

    /**
     * Waits until {@code /editContact} loads and async {@code GET /contacts/:id} populates {@code #firstName}.
     */
    public void waitUntilLoaded() {
        waitUtils.waitForUrlContains("/editContact");
        waitUtils.waitForNonEmptyValue(FIRST_NAME_INPUT);
    }

    /**
     * Updates all editable contact fields using {@code upd*} properties and submits the form.
     *
     * @param contact dataset holding update values
     * @return redirected {@link ContactDetailsPage}
     */
    public ContactDetailsPage updateAndSubmit(ContactData contact) {
        elementUtils.type(FIRST_NAME_INPUT, contact.getUpdFirstName());
        elementUtils.type(LAST_NAME_INPUT, contact.getUpdLastName());
        elementUtils.type(BIRTHDATE_INPUT, contact.getUpdBirthdate());
        elementUtils.type(EMAIL_INPUT, contact.getUpdEmail());
        elementUtils.type(PHONE_INPUT, contact.getUpdPhone());
        elementUtils.type(STREET1_INPUT, contact.getUpdStreet1());
        elementUtils.type(STREET2_INPUT, contact.getUpdStreet2());
        elementUtils.type(CITY_INPUT, contact.getUpdCity());
        elementUtils.type(STATE_PROVINCE_INPUT, contact.getUpdStateProvince());
        elementUtils.type(POSTAL_CODE_INPUT, contact.getUpdPostalCode());
        elementUtils.type(COUNTRY_INPUT, contact.getUpdCountry());
        elementUtils.click(SUBMIT_BUTTON);

        ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
        detailsPage.waitUntilLoaded();
        return detailsPage;
    }

    /**
     * Types a temporary first name without submitting so cancel behavior can be verified.
     *
     * @param temporaryFirstName unsubmitted value
     */
    public void editFirstNameOnly(String temporaryFirstName) {
        elementUtils.type(FIRST_NAME_INPUT, temporaryFirstName);
    }

    /**
     * Clicks Cancel and returns to {@link ContactDetailsPage}.
     *
     * @return {@link ContactDetailsPage}
     */
    public ContactDetailsPage clickCancel() {
        elementUtils.click(CANCEL_BUTTON);
        ContactDetailsPage detailsPage = new ContactDetailsPage(driver);
        detailsPage.waitUntilLoaded();
        return detailsPage;
    }

    /**
     * Waits for and returns any edit validation error message.
     *
     * @return trimmed error message
     */
    public String getErrorMessage() {
        return elementUtils.getNonEmptyText(ERROR_BANNER);
    }
}
