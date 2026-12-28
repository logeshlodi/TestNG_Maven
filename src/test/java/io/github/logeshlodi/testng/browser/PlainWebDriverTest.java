package io.github.logeshlodi.testng.browser;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.support.Site;

/**
 * The very first TestNG + Selenium test, written the plain way: no {@code BaseTest}, no
 * {@code DriverFactory}, no page objects. The class makes its own browser in {@code @BeforeMethod},
 * opens a page in {@code @Test}, checks the title with TestNG's {@code Assert} and closes the browser
 * in {@code @AfterMethod}. Read this one first, then {@link FirstBrowserTest}, which does the same
 * with the framework pieces.
 *
 * <p>Restored from the old version ({@code TestNG_Maven/src/test/java/TestNG_Maven/SimpleTest.java}):
 * the original opened toolsqa.com and set {@code webdriver.chrome.driver} to a driver file on one
 * laptop. Selenium Manager now finds the driver, so that line is gone, and the page is
 * the-internet.herokuapp.com, whose title does not change. {@code HEADLESS=true} (the default on CI)
 * runs the browser without a window; {@code BROWSER=firefox} uses Firefox. TestNG 7.13 marks
 * {@code org.testng.Assert} deprecated in favour of an assertion library (see {@code AssertionTest});
 * the plain first test keeps it because that is what most tutorials and interviews still show.
 */
@SuppressWarnings("deprecation")
public class PlainWebDriverTest {

	WebDriver driver;

	@BeforeMethod
	public void beforeMethod() {
		if (Settings.get("GRID_URL") != null) {
			throw new SkipException("Starts a local browser on purpose; the Grid examples are in grid.xml");
		}
		boolean headless = Boolean.parseBoolean(Settings.get("HEADLESS", Settings.get("CI") != null ? "true" : "false"));
		System.out.println("Starting the browser");
		if ("firefox".equalsIgnoreCase(Settings.get("BROWSER", "chrome"))) {
			FirefoxOptions options = new FirefoxOptions();
			if (headless) {
				options.addArguments("-headless");
			}
			driver = new FirefoxDriver(options);
		} else {
			ChromeOptions options = new ChromeOptions();
			if (headless) {
				options.addArguments("--headless=new");
			}
			driver = new ChromeDriver(options);
		}
	}

	@Test
	public void homePageTitle() {
		String baseUrl = Site.page("https://the-internet.herokuapp.com/", "theinternet/index.html");
		driver.get(baseUrl);

		String expectedTitle = "The Internet";
		String actualTitle = driver.getTitle();
		System.out.println("Title of the page : " + actualTitle);
		Assert.assertEquals(actualTitle, expectedTitle);
	}

	@AfterMethod(alwaysRun = true)
	public void afterMethod() {
		if (driver != null) {
			driver.quit();
		}
		System.out.println("Finished the test");
	}
}
