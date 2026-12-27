package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.support.Site;

/**
 * Downloading a file on a remote (Selenium Grid) browser.
 *
 * <p>Key idea: on Grid the file lands on the node, not on your machine. Selenium 4 can bring it back:
 * set {@code se:downloadsEnabled}, then use {@code getDownloadedFiles()} and {@code downloadFile(...)}.
 *
 * <p>What changed and why: DesiredCapabilities and {@code setVersion("ANY")} are gone in Selenium 4,
 * so ChromeOptions carries everything; the hub address comes from {@code GRID_URL} instead of a fixed
 * LAN IP; the download folder no longer points at one person's Windows profile. *
 * <p>Dec 2026: downloads {@code file_1.txt} from {@code www.selenium.dev/selenium/web/downloads/download.html},
 * the download page the Selenium project keeps for its documentation, instead of a file that only
 * existed in the local practice site.
 */
public class GridDownloadTest {

	@Test(groups = "grid")
	public void downloadOnGrid() throws Exception {
		String gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run this Grid example");
		}

		ChromeOptions options = new ChromeOptions();
		Map<String, Object> chromePrefs = new HashMap<>();
		chromePrefs.put("safebrowsing.enabled", false);
		options.setExperimentalOption("prefs", chromePrefs);
		options.setEnableDownloads(true); // sets se:downloadsEnabled so the Grid keeps the files

		RemoteWebDriver driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		try {
			driver.get(Site.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
			driver.findElement(By.linkText("File 1")).click();

			// Downloads finish in the background: poll the node until the file shows up.
			new FluentWait<>(driver).withTimeout(Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(500))
					.until(remoteDriver -> remoteDriver.getDownloadedFiles().stream().anyMatch(file -> file.getName().equals("file_1.txt")));

			// Copy it from the node to this machine and check it.
			Path downloadFolder = Files.createDirectories(Path.of("target", "downloads", "grid"));
			Files.deleteIfExists(downloadFolder.resolve("file_1.txt")); // downloadFile won't overwrite
			driver.downloadFile("file_1.txt", downloadFolder);
			assertThat(downloadFolder.resolve("file_1.txt")).isNotEmptyFile();
		} finally {
			driver.quit();
		}
	}
}
