package io.github.logeshlodi.testng.grid;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.support.Site;

/**
 * Running a test on Selenium Grid with {@link RemoteWebDriver}: same WebDriver API, the browser runs
 * on a Grid node. Counts the links on a page.
 *
 * <p>Modernized: the Crystal Cruises "legacy" calendar page no longer exists; the Grid address
 * comes from {@code GRID_URL}; DesiredCapabilities merged into options became plain ChromeOptions.
 *
 * <p>Dec 2026: counts the example links on the home page of the-internet.herokuapp.com, a public
 * practice site, instead of the local practice site's home page. With {@code PRACTICE_SITE=local}
 * the Grid must be able to reach this machine: run it with host networking (see
 * {@code docker-compose.yml}) or set {@code SITE_HOST} to an address the Grid can reach.
 */
public class GridLinkCountTest {

	@Test(groups = "grid")
	public void countLinksOnGrid() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run on Selenium Grid");
		}
		ChromeOptions options = BrowserType.chromeOptions(true);
		RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		try {
			driver.get(Site.page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
			List<WebElement> exampleLinks = driver.findElements(By.cssSelector("#content ul li a"));
			System.out.println("Links: " + exampleLinks.size() + " on " + driver.getCurrentUrl()
					+ " (session " + driver.getSessionId() + ")");
			assertThat(exampleLinks).hasSizeGreaterThanOrEqualTo(10);
		} finally {
			driver.quit();
		}
	}
}
