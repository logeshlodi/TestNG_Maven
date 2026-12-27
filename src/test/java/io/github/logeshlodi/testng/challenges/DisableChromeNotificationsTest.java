package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.Site;

/**
 * Blocking "Show notifications?" pop-ups in Chrome.
 *
 * <p>Options must be set before the browser starts. The old version changed them afterwards, so they
 * had no effect, and it never closed the browser. It was a {@code main} method; it is a test now,
 * and it checks the permission with and without the argument so you can see the difference.
 *
 * <p>Dec 2026: asks the browser for the permission with JavaScript on the-internet.herokuapp.com
 * (any page served over https or from localhost can ask), instead of reading it from a page that
 * only existed in the local practice site.
 */
public class DisableChromeNotificationsTest {

	@Test
	public void sitesMayAskByDefault() {
		assertThat(permissionWith(BrowserType.chromeOptions(DriverFactory.headless()))).isEqualTo("prompt");
	}

	@Test
	public void notificationsAreBlocked() {
		ChromeOptions options = BrowserType.chromeOptions(DriverFactory.headless());
		// The argument only hides the "Show notifications?" bubble; the page still sees "prompt".
		options.addArguments("--disable-notifications");
		// The content-setting preference really blocks it (2 = block, 1 = allow), so pages see "denied".
		options.setExperimentalOption("prefs", Map.of("profile.default_content_setting_values.notifications", 2));

		assertThat(permissionWith(options)).isEqualTo("denied");
	}

	private String permissionWith(ChromeOptions options) {
		if (DriverFactory.browser() != BrowserType.CHROME) {
			throw new SkipException("Chrome-only argument");
		}
		WebDriver driver = DriverFactory.start(options);
		driver.manage().timeouts().scriptTimeout(Duration.ofSeconds(10));
		driver.get(Site.page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
		// "prompt" means the site may ask; "denied" means the browser blocks the question.
		// executeAsyncScript waits until the page calls the callback Selenium passes as the last argument.
		return (String) ((JavascriptExecutor) driver).executeAsyncScript(
				"const done = arguments[arguments.length - 1];"
						+ "navigator.permissions.query({ name: 'notifications' })"
						+ ".then(status => done(status.state), () => done('unsupported'));");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
