package gridScript;

import java.net.URI;
import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;

import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

public class Leaftaps {

	@Test
	public void login() throws InterruptedException, MalformedURLException {
		String url = "http://localhost:4444/wd/hub";
		DesiredCapabilities dc  = new DesiredCapabilities();
		
		//dc.setVersion("67.0");
		//dc.setPlatform(Platform.WIN10);
		
		FirefoxOptions options = new FirefoxOptions(dc);

		RemoteWebDriver driver = new RemoteWebDriver(URI.create(url).toURL(), options);
		// Load the URL
		driver.get("http://leaftaps.com/opentaps");
		// Set wait
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
		// Maximize
		driver.manage().window().maximize();
	}
}