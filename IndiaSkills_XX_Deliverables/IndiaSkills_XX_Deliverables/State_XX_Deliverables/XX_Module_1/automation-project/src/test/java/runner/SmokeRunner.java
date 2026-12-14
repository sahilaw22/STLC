package runner;
import io.cucumber.testng.*; import org.testng.annotations.DataProvider;
@CucumberOptions(features="src/test/resources/features",glue={"steps","hooks"},tags="@Smoke",plugin={"pretty","html:target/smoke.html","json:target/smoke.json"})
public class SmokeRunner extends AbstractTestNGCucumberTests {
 @Override @DataProvider(parallel=true) public Object[][] scenarios(){return super.scenarios();}
}
