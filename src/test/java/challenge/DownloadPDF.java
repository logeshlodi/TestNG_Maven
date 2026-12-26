package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.support.ui.FluentWait;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import framework.BrowserType;
import framework.DriverFactory;
import support.Site;

/**
 * Saving a PDF with Firefox instead of opening it in the built-in viewer, using a Firefox profile.
 *
 * <p>Modernized: {@code options.setHeadless} was removed in Selenium 4; the long list of old
 * preferences (download manager windows, toolkit UI, typo'd "enabIedCache" keys) is cut to the four
 * that matter today; the test checks the file.
 *
 * <p>Dec 2026: the PDF comes from the "Download PDF" button of letcode.in/file, a public practice
 * page, instead of a file that only existed in the local practice site.
 */
public class DownloadPDF {

	@Test
	public void downloadPDF() throws Exception {
		if (DriverFactory.remote()) {
			throw new SkipException("Local Firefox only: the file lands on the machine that runs the browser");
		}
		Path folder = Files.createDirectories(Path.of("target", "downloads", "firefox").toAbsolutePath());
		Path expected = folder.resolve("sample.pdf");
		Files.deleteIfExists(expected);

		FirefoxProfile profile = new FirefoxProfile();
		profile.setPreference("browser.download.folderList", 2);        // 2 = use the folder below
		profile.setPreference("browser.download.dir", folder.toString());
		profile.setPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf");
		profile.setPreference("pdfjs.disabled", true);                  // don't open PDFs in the browser

		FirefoxOptions options = BrowserType.firefoxOptions(DriverFactory.headless());
		options.setProfile(profile);

		var driver = DriverFactory.start(options);
		driver.get(Site.page("https://letcode.in/file", "letcode/file.html"));
		driver.findElement(By.id("pdf")).click();

		new FluentWait<>(expected).withTimeout(Duration.ofSeconds(30)).pollingEvery(Duration.ofMillis(250))
				.until(file -> Files.exists(file) && file.toFile().length() > 0);
		assertThat(Files.readAllBytes(expected)).startsWith("%PDF".getBytes());
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
