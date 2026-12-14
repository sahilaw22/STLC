@AccountSetup
Feature: User Account Management
  As a Contact List user
  I want to sign up, log in, log out, and receive validation errors for invalid account operations
  So that my contact workspace remains accessible and protected

  @Smoke @AccountSetup
  Scenario: Sign up a new user account and reach the contact list
    Given the user is on the Contact List login page
    When the user navigates to the Sign Up page
    And the user submits valid registration details for a new unique account
    Then the user should be redirected to the Contact List page

  @Smoke @AccountSetup
  Scenario: Log in with valid user credentials
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user logs in with valid configured credentials
    Then the user should be redirected to the Contact List page

  @Smoke @AccountSetup
  Scenario: Log out from the Contact List page returns to the login page
    Given the user is logged into an isolated Contact List session
    When the user clicks the Logout button
    Then the user should be returned to the Contact List login page

  @Regression @AccountSetup @Validation
  Scenario: Reject login with an invalid password
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user attempts to log in with a valid email and invalid password
    Then the login error message should display "Incorrect username or password"

  @Regression @AccountSetup @Validation
  Scenario: Reject sign up when email address is already in use
    Given a registered user account exists for login
    And the user is on the Contact List login page
    When the user navigates to the Sign Up page
    And the user submits registration details using an already registered email
    Then the sign up error message should contain "Email address is already in use"
