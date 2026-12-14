package runner;
import io.cucumber.testng.*;
@CucumberOptions(features="src/test/resources/features",glue={"steps","hooks"},tags="@Regression",plugin={"pretty","html:target/regression.html","json:target/regression.json"})
public class RegressionRunner extends AbstractTestNGCucumberTests {}
