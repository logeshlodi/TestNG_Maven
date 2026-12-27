package io.github.logeshlodi.testng.grid;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.support.Site;

/**
 * Firefox on Selenium Grid against TestLeaf's public Leaftaps login page (live site).
 *
 * <p>Modernized: {@code new FirefoxOptions(DesiredCapabilities)} is gone in Selenium 4; the Grid
 * address comes from {@code GRID_URL}; the test asserts the page loaded.
 *
 * <p>Dec 2026: this test was in no suite, so nothing ever ran it. It now runs in {@code grid.xml}
 * (the live run starts a Grid for it), with a small local copy of the login form for
 * {@code PRACTICE_SITE=local}, and waits for the form because the CRM is slow to answer.
 */
public class GridFirefoxLoginTest {

	@Test(groups = { "grid", "live" })
	public void loginPageOnGrid() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run on Selenium Grid");
		}
		FirefoxOptions options = BrowserType.firefoxOptions(true);
		RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		try {
			driver.get(Site.page("https://leaftaps.com/opentaps/control/main", "leaftaps/main.html"));
			assertThat(new WebDriverWait(driver, Duration.ofSeconds(30))
					.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).isDisplayed()).isTrue();
			assertThat(driver.findElement(By.className("decorativeSubmit")).isDisplayed()).isTrue();
		} finally {
			driver.quit();
		}
	}
}
