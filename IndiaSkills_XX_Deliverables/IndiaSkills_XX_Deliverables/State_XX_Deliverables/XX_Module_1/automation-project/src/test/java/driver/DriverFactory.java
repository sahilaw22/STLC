package driver;
import org.openqa.selenium.WebDriver; import org.openqa.selenium.chrome.ChromeDriver; import org.openqa.selenium.firefox.FirefoxDriver; import org.openqa.selenium.edge.EdgeDriver;
/** Thread-local browser instance for parallel scenario isolation. */
public final class DriverFactory {
 private static final ThreadLocal<WebDriver> D=new ThreadLocal<>(); private DriverFactory(){}
 public static WebDriver get(){if(D.get()==null){String b=System.getProperty("browser","chrome"); WebDriver x=switch(b){case "firefox"->new FirefoxDriver();case "edge"->new EdgeDriver();default->new ChromeDriver();};x.manage().window().maximize();D.set(x);}return D.get();}
 public static void quit(){if(D.get()!=null){D.get().quit();D.remove();}}
}
