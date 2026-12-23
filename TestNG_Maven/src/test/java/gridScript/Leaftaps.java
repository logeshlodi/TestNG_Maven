package gridScript;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;

import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

import config.Settings;
import framework.BrowserType;

/**
 * Firefox on Selenium Grid against TestLeaf's public Leaftaps login page (live site).
 *
 * <p>Modernized: {@code new FirefoxOptions(DesiredCapabilities)} is gone in Selenium 4; the Grid
 * address comes from {@code GRID_URL}; the test asserts the page loaded.
 */
public class Leaftaps {

	@Test(groups = { "grid", "live" })
	public void login() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run on Selenium Grid");
		}
		FirefoxOptions options = BrowserType.firefoxOptions(true);
		RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		try {
			driver.get("http://leaftaps.com/opentaps");
			assertThat(driver.findElement(By.id("username")).isDisplayed()).isTrue();
		} finally {
			driver.quit();
		}
	}
}
