package gridScript;

import java.net.URI;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.annotations.Test;

public class CrystalCruises {

	@Test
	public void crystalCruises() throws InterruptedException, MalformedURLException, UncheckedIOException {

		/*
		 * DesiredCapabilities dc = new DesiredCapabilities();
		 * dc.setBrowserName("firefox"); dc.setVersion("67.0");
		 * dc.setPlatform(Platform.WIN10);
		 */
		DesiredCapabilities dc = new DesiredCapabilities();
		dc.setBrowserName("chrome");
		ChromeOptions options = new ChromeOptions();
		options.merge(dc);  
		RemoteWebDriver driver = new RemoteWebDriver(URI.create("http://localhost:4444/wd/hub").toURL(), options);

		// Load the URL
		driver.get("http://legacy.crystalcruises.com/Calendar.aspx");

		// Maximize
		driver.manage().window().maximize();

		// Enter the UserName
		List<WebElement> allQuotes = driver.findElements(By.linkText("Request A Quote".toUpperCase()));

		// Print the number of quote
		int count = allQuotes.size();
		System.out.println(count);
		//
		System.out.println(driver.getCurrentUrl());

	}
}