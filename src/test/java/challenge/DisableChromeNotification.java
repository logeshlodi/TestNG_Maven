package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import framework.BrowserType;
import framework.DriverFactory;
import support.LocalSite;

/**
 * Blocking "Show notifications?" pop-ups in Chrome.
 *
 * <p>Options must be set before the browser starts. The old version changed them afterwards, so they
 * had no effect, and it never closed the browser. It was a {@code main} method; it is a test now,
 * and it checks the permission with and without the argument so you can see the difference.
 */
public class DisableChromeNotification {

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
		driver.get(LocalSite.page("notifications.html"));
		By permission = By.id("permission");
		new WebDriverWait(driver, Duration.ofSeconds(5))
				.until(ExpectedConditions.not(ExpectedConditions.textToBe(permission, "checking")));
		return driver.findElement(permission).getText();
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
