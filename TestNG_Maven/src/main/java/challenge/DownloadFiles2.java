package challenge;

import java.net.URI;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

import config.Settings;

/**
 * Downloading a file on a remote (Selenium Grid) browser.
 *
 * <p>Key idea: on Grid the file lands on the node, not on your machine. Selenium 4 can bring it back:
 * set {@code se:downloadsEnabled}, then use {@code getDownloadableFiles()} and {@code downloadFile(...)}.
 *
 * <p>What changed and why: DesiredCapabilities and {@code setVersion("ANY")} are gone in Selenium 4,
 * so ChromeOptions carries everything; the hub address comes from {@code GRID_URL} instead of a fixed
 * LAN IP; the download folder no longer points at one person's Windows profile.
 */
public class DownloadFiles2 {

	@Test
	public void downloadFiles() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run this Grid example");
		}

		ChromeOptions options = new ChromeOptions();
		Map<String, Object> prefs = new HashMap<>();
		prefs.put("safebrowsing.enabled", false);
		options.setExperimentalOption("prefs", prefs);
		options.setEnableDownloads(true); // sets se:downloadsEnabled so the Grid keeps the files

		RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		try {
			driver.get("https://the-internet.herokuapp.com/download");
			driver.findElement(By.cssSelector("#content a")).click();
			Thread.sleep(2000); // the download needs a moment; a FluentWait on getDownloadedFiles() is better
			System.out.println("Files on the Grid node: " + driver.getDownloadedFiles());
		} finally {
			driver.quit();
		}
	}
}
