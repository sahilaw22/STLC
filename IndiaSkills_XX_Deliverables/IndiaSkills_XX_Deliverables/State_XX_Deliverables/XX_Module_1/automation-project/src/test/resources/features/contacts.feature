@Smoke @Contacts
Feature: Contact List operations
 Scenario: Login
  Given I open the Contact List app
  When I sign in using configured credentials
  Then the contact list is displayed
 @Smoke
 Scenario: Add a contact
  Given I am authenticated
  When I add contact "Aarav" "Sharma"
  Then contact "Aarav Sharma" appears in the list
 @Regression
 Scenario: Invalid login
  Given I open the Contact List app
  When I sign in with invalid credentials
  Then login is rejected
