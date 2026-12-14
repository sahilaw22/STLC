@ContactCRUD
Feature: Contact List CRUD Operations and Validation
  As an authenticated Contact List user
  I want to create, view, edit, delete, and validate contacts using parameterized test data
  So that my address book stays accurate across all workflows

  Background:
    Given the user is logged into the Contact List application

  @Smoke @ContactCRUD
  Scenario Outline: Create a new contact from parameterized dataset
    When the user creates a contact using dataset <datasetIndex>
    Then the created contact should appear in the contact list

    Examples:
      | datasetIndex |
      | 0            |
      | 1            |

  @Smoke @ContactCRUD
  Scenario: View existing contact details from the contact list
    Given the user has created a contact using dataset 0
    When the user opens the created contact from the contact list
    Then the contact details page should display the created contact information

  @Smoke @ContactCRUD
  Scenario: Edit an existing contact using parameterized update fields
    Given the user has created a contact using dataset 0
    And the user opens the created contact from the contact list
    When the user edits the contact using updated fields from dataset 0
    Then the contact details page should display the updated contact information

  @Smoke @ContactCRUD
  Scenario: Delete an existing contact and verify removal
    Given the user has created a contact using dataset 1
    And the user opens the created contact from the contact list
    When the user deletes the contact and confirms the alert
    Then the deleted contact should no longer appear in the contact list

  @Regression @ContactCRUD @Validation
  Scenario: Reject creating a contact without a required last name
    When the user attempts to create a contact from dataset 0 without a last name
    Then the contact form error message should contain "Path `lastName` is required."

  @Regression @ContactCRUD @Validation
  Scenario: Reject creating a contact with an invalid email format
    When the user attempts to create a contact from dataset 0 with invalid email "invalid-email-format"
    Then the contact form error message should contain "Email is invalid"

  @Regression @ContactCRUD @Validation
  Scenario: Cancel editing a contact preserves original details
    Given the user has created a contact using dataset 1
    And the user opens the created contact from the contact list
    When the user starts editing the contact, modifies the first name, and cancels
    Then the contact details page should still display the created contact information
