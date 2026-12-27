package io.github.logeshlodi.testng.grid;

import java.net.URI;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class SauceLabsFrameTest {
	// Sauce Labs credentials come from the environment (or -D system properties),
	// never from the code. Set SAUCE_USERNAME and SAUCE_ACCESS_KEY locally or as CI secrets.
	private static final String SAUCE_URL = "https://ondemand.saucelabs.com:443/wd/hub";

	private static String setting(String name) {
		String value = System.getenv(name);
		if (value == null || value.isEmpty()) {
			value = System.getProperty(name);
		}
		return value;
	}
	
	

	@Test(groups = "cloud")
	public void frameOnSauceLabs() throws InterruptedException, MalformedURLException {
		String username = setting("SAUCE_USERNAME");
		String accessKey = setting("SAUCE_ACCESS_KEY");
		if (username == null || username.isEmpty() || accessKey == null || accessKey.isEmpty()) {
			throw new SkipException("Set SAUCE_USERNAME and SAUCE_ACCESS_KEY to run this test on Sauce Labs");
		}
		
		// Selenium 4 style: browser options plus a vendor block, no DesiredCapabilities.
		ChromeOptions options = new ChromeOptions();
		options.setPlatformName("Windows 11");

		Map<String, Object> sauceOptions = new HashMap<>();
		sauceOptions.put("username", username);
		sauceOptions.put("accessKey", accessKey);
		options.setCapability("sauce:options", sauceOptions);

		RemoteWebDriver driver = new RemoteWebDriver(
				URI.create(SAUCE_URL).toURL(), options);
		
		//Load the URL
		driver.get("https://jqueryui.com/draggable/");
		
		WebElement demoFrame = driver.findElement(By.className("demo-frame"));
		
		// switch to the frame
		driver.switchTo().frame(demoFrame);
		
		// Get the text of the draggable
		System.out.println(driver.findElement(By.id("draggable")).getText());
		
		// come out frame
		driver.switchTo().defaultContent();
		
		// Click on the Download
		driver.findElement(By.linkText("Download")).click();
		driver.quit();
	}
}