package hooks;
import driver.DriverFactory; import io.cucumber.java.*; import org.openqa.selenium.*;
public class Hooks {
 @Before public void start(){DriverFactory.get();}
 @After public void stop(Scenario s){try{if(s.isFailed())s.attach(((TakesScreenshot)DriverFactory.get()).getScreenshotAs(OutputType.BYTES),"image/png","failure");}finally{DriverFactory.quit();}}
}
