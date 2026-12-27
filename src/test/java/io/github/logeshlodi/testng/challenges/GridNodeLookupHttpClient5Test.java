package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.support.Site;

/**
 * Same Grid download as {@link GridNodeLookupTest}, second approach: the node lookup goes through
 * {@link ActiveNodeDeterminer} (Apache HttpClient 5) instead of the JDK HttpClient, and the Firefox
 * profile keeps the longer list of download preferences from the laptop version (PDF viewer off,
 * PDF and Excel types saved without a dialog).
 *
 * <p>Laptop version: Grid at a fixed LAN address, {@code DesiredCapabilities} wrapping the Firefox
 * options, a leafground download page and {@code Thread.sleep(10000)}. Here: {@code GRID_URL},
 * {@code FirefoxOptions} passed straight to {@link RemoteWebDriver}, the local practice site, and an
 * assertion on the node instead of a sleep.
 *
 * <p>Dec 2026: the download now comes from {@code www.selenium.dev/selenium/web/downloads/download.html}
 * (Selenium's own download page) instead of a file that only existed in the local practice site.
 *
 * <p>Run: {@code docker compose up -d}, then
 * {@code GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml}.
 */
public class GridNodeLookupHttpClient5Test {

	private RemoteWebDriver driver;
	private ActiveNodeDeterminer nodeDeterminer;

	@BeforeClass
	public void setup() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run this Grid example");
		}
		nodeDeterminer = new ActiveNodeDeterminer(gridUrl);

		String downloadTypes = "text/plain,application/octet-stream,application/pdf,application/x-pdf,"
				+ "application/vnd.pdf,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet,"
				+ "application/vnd.ms-excel";

		FirefoxProfile profile = new FirefoxProfile();
		profile.setPreference("browser.download.folderList", 2);
		profile.setPreference("browser.download.manager.showWhenStarting", false);
		profile.setPreference("browser.download.useToolkitUI", false);
		profile.setPreference("browser.helperApps.alwaysAsk.force", false);
		profile.setPreference("browser.helperApps.neverAsk.saveToDisk", downloadTypes);
		profile.setPreference("browser.helperApps.neverAsk.openFile", downloadTypes);
		profile.setPreference("pdfjs.disabled", true); // save PDFs instead of opening them in the viewer

		FirefoxOptions options = new FirefoxOptions();
		options.setProfile(profile);

		driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
	}

	@Test(groups = "grid")
	public void printNodeAndDownload() {
		ActiveNodeDeterminer.GridNode node = nodeDeterminer.getNodeInfoForSession(driver.getSessionId());
		System.out.println("Node : " + node);
		assertThat(node.getNodeIp()).isNotBlank();
		assertThat(node.getNodePort()).isPositive();

		driver.get(Site.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
		driver.findElement(By.linkText("File 1")).click();
	}

	@AfterClass(alwaysRun = true)
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
