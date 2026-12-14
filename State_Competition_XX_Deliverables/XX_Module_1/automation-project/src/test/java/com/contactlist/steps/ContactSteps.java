package com.contactlist.steps;

import com.contactlist.context.TestContext;
import com.contactlist.driver.DriverManager;
import com.contactlist.models.ContactData;
import com.contactlist.pages.AddContactPage;
import com.contactlist.pages.ContactDetailsPage;
import com.contactlist.pages.ContactListPage;
import com.contactlist.pages.EditContactPage;
import com.contactlist.utils.ScreenshotUtils;
import com.contactlist.utils.TestDataReader;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.testng.Assert;

/**
 * Step definitions covering parameterized Contact List CRUD operations and form validations.
 */
public class ContactSteps {

    @Given("the user has created a contact using dataset {int}")
    @When("the user creates a contact using dataset {int}")
    public void theUserCreatesAContactUsingDataset(int datasetIndex) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        TestContext.get().setActiveContact(contact);

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
        listPage.waitUntilLoaded();
    }

    @Then("the created contact should appear in the contact list")
    public void theCreatedContactShouldAppearInTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        Assert.assertTrue(listPage.isContactPresent(contact.getFullName(), contact.getEmail()),
                "Created contact '" + contact.getFullName() + "' was not found in contact table");
        ScreenshotUtils.capture("contact_created_" + contact.getDatasetKey());
    }

    @When("the user opens the created contact from the contact list")
    public void theUserOpensTheCreatedContactFromTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        listPage.openContactDetails(contact.getFullName(), contact.getEmail());
    }

    @Then("the contact details page should display the created contact information")
    @Then("the contact details page should still display the created contact information")
    public void theContactDetailsPageShouldDisplayTheCreatedContactInformation() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.waitUntilLoaded();

        Assert.assertEquals(detailsPage.getHeadingText(), "Contact Details", "Unexpected heading on Contact Details");
        Assert.assertEquals(detailsPage.getFirstName(), contact.getFirstName(), "First name mismatch");
        Assert.assertEquals(detailsPage.getLastName(), contact.getLastName(), "Last name mismatch");
        Assert.assertEquals(detailsPage.getBirthdate(), contact.getBirthdate(), "Birthdate mismatch");
        Assert.assertEquals(detailsPage.getEmail(), contact.getEmail().toLowerCase(), "Email mismatch");
        Assert.assertEquals(detailsPage.getPhone(), contact.getPhone(), "Phone mismatch");
        Assert.assertEquals(detailsPage.getStreet1(), contact.getStreet1(), "Street1 mismatch");
        Assert.assertEquals(detailsPage.getStreet2(), contact.getStreet2(), "Street2 mismatch");
        Assert.assertEquals(detailsPage.getCity(), contact.getCity(), "City mismatch");
        Assert.assertEquals(detailsPage.getStateProvince(), contact.getStateProvince(), "State/Province mismatch");
        Assert.assertEquals(detailsPage.getPostalCode(), contact.getPostalCode(), "Postal code mismatch");
        Assert.assertEquals(detailsPage.getCountry(), contact.getCountry(), "Country mismatch");
        ScreenshotUtils.capture("contact_details_verified");
    }

    @When("the user edits the contact using updated fields from dataset {int}")
    public void theUserEditsTheContactUsingUpdatedFieldsFromDataset(int datasetIndex) {
        ContactData active = TestContext.get().getActiveContact();
        if (active == null) {
            active = TestDataReader.getContactDataset(datasetIndex)
                    .withUniqueSuffix(TestContext.get().getUniqueSuffix());
            TestContext.get().setActiveContact(active);
        }
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        EditContactPage editPage = detailsPage.clickEditContact();
        Assert.assertEquals(editPage.getHeadingText(), "Edit Contact", "Unexpected heading on Edit Contact");
        editPage.updateAndSubmit(active);
    }

    @Then("the contact details page should display the updated contact information")
    public void theContactDetailsPageShouldDisplayTheUpdatedContactInformation() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.waitUntilLoaded();

        Assert.assertEquals(detailsPage.getHeadingText(), "Contact Details", "Unexpected heading after update");
        Assert.assertEquals(detailsPage.getFirstName(), contact.getUpdFirstName(), "Updated first name mismatch");
        Assert.assertEquals(detailsPage.getLastName(), contact.getUpdLastName(), "Updated last name mismatch");
        Assert.assertEquals(detailsPage.getBirthdate(), contact.getUpdBirthdate(), "Updated birthdate mismatch");
        Assert.assertEquals(detailsPage.getEmail(), contact.getUpdEmail().toLowerCase(), "Updated email mismatch");
        Assert.assertEquals(detailsPage.getPhone(), contact.getUpdPhone(), "Updated phone mismatch");
        Assert.assertEquals(detailsPage.getStreet1(), contact.getUpdStreet1(), "Updated street1 mismatch");
        Assert.assertEquals(detailsPage.getStreet2(), contact.getUpdStreet2(), "Updated street2 mismatch");
        Assert.assertEquals(detailsPage.getCity(), contact.getUpdCity(), "Updated city mismatch");
        Assert.assertEquals(detailsPage.getStateProvince(), contact.getUpdStateProvince(), "Updated state mismatch");
        Assert.assertEquals(detailsPage.getPostalCode(), contact.getUpdPostalCode(), "Updated postal code mismatch");
        Assert.assertEquals(detailsPage.getCountry(), contact.getUpdCountry(), "Updated country mismatch");
        ScreenshotUtils.capture("contact_updated_verified");
    }

    @When("the user deletes the contact and confirms the alert")
    public void theUserDeletesTheContactAndConfirmsTheAlert() {
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        detailsPage.deleteAndConfirm();
    }

    @Then("the deleted contact should no longer appear in the contact list")
    public void theDeletedContactShouldNoLongerAppearInTheContactList() {
        ContactData contact = TestContext.get().getActiveContact();
        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        Assert.assertFalse(listPage.isContactPresent(contact.getFullName(), contact.getEmail()),
                "Deleted contact '" + contact.getFullName() + "' still appeared in contact list");
        ScreenshotUtils.capture("contact_deleted_verified");
    }

    @When("the user attempts to create a contact from dataset {int} without a last name")
    public void theUserAttemptsToCreateAContactFromDatasetWithoutALastName(int datasetIndex) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        contact.setLastName("");

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
    }

    @When("the user attempts to create a contact from dataset {int} with invalid email {string}")
    public void theUserAttemptsToCreateAContactFromDatasetWithInvalidEmail(int datasetIndex, String invalidEmail) {
        ContactData contact = TestDataReader.getContactDataset(datasetIndex)
                .withUniqueSuffix(TestContext.get().getUniqueSuffix());
        contact.setEmail(invalidEmail);

        ContactListPage listPage = new ContactListPage(DriverManager.getDriver());
        AddContactPage addContactPage = listPage.clickAddContact();
        addContactPage.fillAndSubmit(contact);
    }

    @Then("the contact form error message should contain {string}")
    public void theContactFormErrorMessageShouldContain(String expectedFragment) {
        AddContactPage addContactPage = new AddContactPage(DriverManager.getDriver());
        String actualError = addContactPage.getErrorMessage();
        Assert.assertTrue(actualError.contains(expectedFragment),
                "Expected error '" + actualError + "' to contain '" + expectedFragment + "'");
        ScreenshotUtils.capture("contact_validation_error");
    }

    @When("the user starts editing the contact, modifies the first name, and cancels")
    public void theUserStartsEditingTheContactModifiesTheFirstNameAndCancels() {
        ContactDetailsPage detailsPage = new ContactDetailsPage(DriverManager.getDriver());
        EditContactPage editPage = detailsPage.clickEditContact();
        editPage.editFirstNameOnly("UnsavedEdit");
        editPage.clickCancel();
    }
}
