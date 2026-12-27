package io.github.logeshlodi.testng.framework;

import java.net.MalformedURLException;
import java.net.URI;
import java.time.Duration;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;

import io.github.logeshlodi.testng.config.Settings;

/**
 * Starts and stops browsers for tests.
 *
 * <p>Patterns used:
 * <ul>
 *   <li><b>Factory</b>: tests ask for "a browser" and get the right one for the run, local or remote.</li>
 *   <li><b>ThreadLocal</b>: every test thread gets its own WebDriver, which is what makes
 *       {@code parallel="methods"} safe. A shared static driver is the classic parallel-run bug.</li>
 *   <li><b>Configuration over code</b>: the run decides the browser, not the test.</li>
 * </ul>
 *
 * <p>Settings (environment variable or -D property):
 * <ul>
 *   <li>{@code BROWSER}: chrome (default), firefox or edge</li>
 *   <li>{@code HEADLESS}: true or false. Defaults to true on CI servers (when {@code CI} is set) and
 *       false on your machine, so you can watch the browser while learning.</li>
 *   <li>{@code GRID_URL}: when set, browsers start on that Selenium Grid instead of locally.</li>
 * </ul>
 */
public final class DriverFactory {

	private static final ThreadLocal<WebDriver> DRIVER = new ThreadLocal<>();

	private DriverFactory() {
	}

	/** Starts a browser for this thread using the run's settings. */
	public static WebDriver start() {
		BrowserType browser = BrowserType.from(Settings.get("BROWSER", "chrome"));
		return start(browser.options(headless()));
	}

	/**
	 * Starts a browser for this thread with options the caller built, for example with download
	 * preferences or mobile emulation. Use {@link #browser()} and {@link #headless()} to build them.
	 */
	public static WebDriver start(Capabilities options) {
		quit();
		BrowserType browser = BrowserType.from(options.getBrowserName().replace("MicrosoftEdge", "edge"));
		String gridUrl = Settings.get("GRID_URL");
		WebDriver driver;
		if (gridUrl == null) {
			driver = browser.local(options);
		} else {
			RemoteWebDriver remoteDriver = new RemoteWebDriver(toUrl(gridUrl), options);
			// Lets sendKeys upload files from this machine to the Grid node.
			remoteDriver.setFileDetector(new LocalFileDetector());
			driver = remoteDriver;
		}
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(60));
		DRIVER.set(driver);
		return driver;
	}

	/** The browser started for the current thread. */
	public static WebDriver get() {
		WebDriver driver = DRIVER.get();
		if (driver == null) {
			throw new IllegalStateException("No browser for this thread. Call DriverFactory.start() first.");
		}
		return driver;
	}

	/** Quits this thread's browser, if any. Safe to call twice. */
	public static void quit() {
		WebDriver driver = DRIVER.get();
		if (driver != null) {
			try {
				driver.quit();
			} finally {
				DRIVER.remove();
			}
		}
	}

	/** The browser this run uses. */
	public static BrowserType browser() {
		return BrowserType.from(Settings.get("BROWSER", "chrome"));
	}

	/** Whether this run is headless. */
	public static boolean headless() {
		String fallback = Settings.get("CI") != null ? "true" : "false";
		return Boolean.parseBoolean(Settings.get("HEADLESS", fallback));
	}

	/** True when browsers run on a Selenium Grid rather than on this machine. */
	public static boolean remote() {
		return Settings.get("GRID_URL") != null;
	}

	private static java.net.URL toUrl(String url) {
		try {
			return URI.create(url).toURL();
		} catch (MalformedURLException e) {
			throw new IllegalArgumentException("GRID_URL is not a valid URL: " + url, e);
		}
	}
}
