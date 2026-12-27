package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.Site;

/**
 * Saving a PDF with Firefox instead of opening it in the built-in viewer, using a Firefox profile.
 *
 * <p>Modernized: {@code options.setHeadless} was removed in Selenium 4; the long list of old
 * preferences (download manager windows, toolkit UI, typo'd "enabIedCache" keys) is cut to the four
 * that matter today; the test checks the file.
 *
 * <p>Dec 2026: the PDF comes from the "Download PDF" button of letcode.in/file, a public practice
 * page, instead of a file that only existed in the local practice site. LetCode shows adverts, so
 * the click scrolls the button clear of them first (see {@link #clickPastAdverts}), and clicks
 * again when an advert took the click and no file came.
 */
public class FirefoxPdfDownloadTest {

	@Test
	public void downloadPdfWithFirefoxProfile() throws Exception {
		if (DriverFactory.remote()) {
			throw new SkipException("Local Firefox only: the file lands on the machine that runs the browser");
		}
		Path downloadFolder = Files.createDirectories(Path.of("target", "downloads", "firefox").toAbsolutePath());
		Path expectedFile = downloadFolder.resolve("sample.pdf");
		Files.deleteIfExists(expectedFile);

		FirefoxProfile profile = new FirefoxProfile();
		profile.setPreference("browser.download.folderList", 2);        // 2 = use the folder below
		profile.setPreference("browser.download.dir", downloadFolder.toString());
		profile.setPreference("browser.helperApps.neverAsk.saveToDisk", "application/pdf");
		profile.setPreference("pdfjs.disabled", true);                  // don't open PDFs in the browser

		FirefoxOptions options = BrowserType.firefoxOptions(DriverFactory.headless());
		options.setProfile(profile);

		var driver = DriverFactory.start(options);
		// An advert can take the click (a full-page "vignette" advert opens instead of the download),
		// so open the page again and click once more if no file came.
		for (int attempt = 1; attempt <= 3 && !downloaded(expectedFile); attempt++) {
			driver.get(Site.page("https://letcode.in/file", "letcode/file.html"));
			clickPastAdverts(driver, driver.findElement(By.id("pdf")));
			try {
				new FluentWait<>(expectedFile).withTimeout(Duration.ofSeconds(15)).pollingEvery(Duration.ofMillis(250))
						.until(FirefoxPdfDownloadTest::downloaded);
			} catch (TimeoutException noFileYet) {
				System.out.println("No file after click " + attempt + " (on " + driver.getCurrentUrl() + "), trying again");
			}
		}
		assertThat(expectedFile).as("downloaded PDF").isNotEmptyFile();
		assertThat(Files.readAllBytes(expectedFile)).startsWith("%PDF".getBytes());
	}

	/** Firefox makes an empty file first and fills it when the download ends. */
	private static boolean downloaded(Path file) {
		return Files.exists(file) && file.toFile().length() > 0;
	}

	/**
	 * LetCode shows adverts, and one can sit over the button ({@code ElementClickInterceptedException}).
	 * Scroll the button to the middle of the window and try again for a few seconds; as a last
	 * resort click it with JavaScript, which skips the "is it covered?" check a real click makes.
	 */
	static void clickPastAdverts(WebDriver driver, WebElement button) {
		try {
			new WebDriverWait(driver, Duration.ofSeconds(10)).ignoring(ElementClickInterceptedException.class)
					.until(browser -> {
						((JavascriptExecutor) browser).executeScript("arguments[0].scrollIntoView({block: 'center'});", button);
						button.click();
						return true;
					});
		} catch (TimeoutException stillCovered) {
			((JavascriptExecutor) driver).executeScript("arguments[0].click();", button);
		}
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
