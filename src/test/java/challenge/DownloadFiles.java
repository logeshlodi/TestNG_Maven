package challenge;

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

import framework.BrowserType;
import framework.DriverFactory;
import support.Site;

/**
 * Downloading a file with Chrome into a folder you choose, then checking it arrived.
 *
 * <p>Key points: Chrome preferences go in {@code prefs}; the folder must be an absolute path;
 * downloads finish in the background, so wait for the file instead of sleeping.
 *
 * <p>Modernized: saves into {@code target/downloads} instead of one person's Windows profile, and
 * checks the file. For downloads on a Selenium Grid see {@link DownloadFiles2}.
 *
 * <p>Dec 2026: downloads {@code file_1.txt} from Selenium's own download page,
 * {@code www.selenium.dev/selenium/web/downloads/download.html}, instead of a file that only
 * existed in the local practice site (the original win-rar.com download is not a practice page).
 */
public class DownloadFiles {

	@Test
	public void downloadFiles() throws IOException {
		if (DriverFactory.remote() || DriverFactory.browser() != BrowserType.CHROME) {
			throw new SkipException("Local Chrome only; DownloadFiles2 shows downloads on a Grid");
		}
		Path folder = Files.createDirectories(Path.of("target", "downloads").toAbsolutePath());
		Path expected = folder.resolve("file_1.txt");
		Files.deleteIfExists(expected);

		ChromeOptions options = BrowserType.chromeOptions(DriverFactory.headless());
		Map<String, Object> prefs = new HashMap<>();
		prefs.put("download.default_directory", folder.toString()); // where files go
		prefs.put("download.prompt_for_download", false);           // no "Save as" dialog
		prefs.put("safebrowsing.enabled", true);
		options.setExperimentalOption("prefs", prefs);

		var driver = DriverFactory.start(options);
		driver.get(Site.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
		driver.findElement(By.linkText("File 1")).click();

		new FluentWait<>(expected).withTimeout(Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(250))
				.until(file -> Files.exists(file) && file.toFile().length() > 0);
		assertThat(expected).isNotEmptyFile();
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
