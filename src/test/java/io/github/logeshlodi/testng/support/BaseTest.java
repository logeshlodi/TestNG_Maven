package io.github.logeshlodi.testng.support;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

import io.github.logeshlodi.testng.framework.DriverFactory;

/**
 * Parent class for browser tests: a fresh browser before every test method, closed after it.
 *
 * <p>Why per method: each test starts clean, so one test's cookies or open dialogs can't break the
 * next (test isolation), and methods can run in parallel because the driver is per thread.
 * {@code alwaysRun = true} makes sure the browser closes even when a test fails or is skipped.
 */
@Listeners(ScreenshotOnFailureListener.class)
public abstract class BaseTest {

	protected WebDriver driver;

	@BeforeMethod(alwaysRun = true)
	public void startBrowser() {
		driver = DriverFactory.start();
	}

	@AfterMethod(alwaysRun = true)
	public void closeBrowser() {
		DriverFactory.quit();
	}

	/**
	 * The practice page for this example: {@code liveUrl} by default, {@code localCopy} (a file in
	 * {@code src/test/resources/site}) when {@code PRACTICE_SITE=local}. See {@link Site}.
	 */
	protected static String page(String liveUrl, String localCopy) {
		return Site.page(liveUrl, localCopy);
	}
}
