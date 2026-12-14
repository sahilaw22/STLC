package steps;
import driver.DriverFactory; import io.cucumber.java.en.*; import org.testng.Assert;
/** Implement TODOs after inspecting the current app DOM and API docs. */
public class ContactSteps {
 @Given("I open the Contact List app") public void open(){DriverFactory.get().get("https://thinking-tester-contact-list.herokuapp.com/");}
 @When("I sign in using configured credentials") public void login(){throw new UnsupportedOperationException("TODO: implement login using CONTACT_LIST_EMAIL and CONTACT_LIST_PASSWORD");}
 @Then("the contact list is displayed") public void shown(){Assert.assertTrue(DriverFactory.get().getCurrentUrl().toLowerCase().contains("contactlist"));}
 @Given("I am authenticated") public void auth(){throw new UnsupportedOperationException("TODO: authenticate test user");}
 @When("I add contact {string} {string}") public void add(String first,String last){throw new UnsupportedOperationException("TODO: inspect Add Contact DOM and implement");}
 @Then("contact {string} appears in the list") public void exists(String name){Assert.assertTrue(DriverFactory.get().getPageSource().contains(name));}
 @When("I sign in with invalid credentials") public void invalid(){throw new UnsupportedOperationException("TODO: implement invalid login");}
 @Then("login is rejected") public void rejected(){Assert.assertFalse(DriverFactory.get().getCurrentUrl().toLowerCase().contains("contactlist"));}
}
