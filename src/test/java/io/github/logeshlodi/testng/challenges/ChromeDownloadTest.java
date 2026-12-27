package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.Site;

/**
 * Downloading a file with Chrome into a folder you choose, then checking it arrived.
 *
 * <p>Key points: Chrome preferences go in {@code prefs}; the folder must be an absolute path;
 * downloads finish in the background, so wait for the file instead of sleeping.
 *
 * <p>Modernized: saves into {@code target/downloads} instead of one person's Windows profile, and
 * checks the file. For downloads on a Selenium Grid see {@link GridDownloadTest}.
 *
 * <p>Dec 2026: downloads {@code file_1.txt} from Selenium's own download page,
 * {@code www.selenium.dev/selenium/web/downloads/download.html}, instead of a file that only
 * existed in the local practice site (the original win-rar.com download is not a practice page).
 */
public class ChromeDownloadTest {

	@Test
	public void downloadWithChromePrefs() throws IOException {
		if (DriverFactory.remote() || DriverFactory.browser() != BrowserType.CHROME) {
			throw new SkipException("Local Chrome only; GridDownloadTest shows downloads on a Grid");
		}
		Path downloadFolder = Files.createDirectories(Path.of("target", "downloads").toAbsolutePath());
		Path expectedFile = downloadFolder.resolve("file_1.txt");
		Files.deleteIfExists(expectedFile);

		ChromeOptions options = BrowserType.chromeOptions(DriverFactory.headless());
		Map<String, Object> chromePrefs = new HashMap<>();
		chromePrefs.put("download.default_directory", downloadFolder.toString()); // where files go
		chromePrefs.put("download.prompt_for_download", false);           // no "Save as" dialog
		chromePrefs.put("safebrowsing.enabled", true);
		options.setExperimentalOption("prefs", chromePrefs);

		var driver = DriverFactory.start(options);
		driver.get(Site.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
		driver.findElement(By.linkText("File 1")).click();

		new FluentWait<>(expectedFile).withTimeout(Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(250))
				.until(file -> Files.exists(file) && file.toFile().length() > 0);
		assertThat(expectedFile).isNotEmptyFile();
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
