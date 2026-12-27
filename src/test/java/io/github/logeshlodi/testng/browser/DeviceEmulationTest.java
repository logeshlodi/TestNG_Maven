package io.github.logeshlodi.testng.browser;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.SkipException;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.Site;

/**
 * Testing a mobile layout with Chrome's device emulation: a phone-sized screen, touch and a mobile
 * user agent, without a phone.
 *
 * <p>Modernized: the old version ran on CrossBrowserTesting, a cloud service that has since shut
 * down, and crashed with a NullPointerException when its environment variables were missing.
 * Device emulation is free and runs anywhere Chrome runs. For real devices, use a device cloud
 * (BrowserStack, Sauce Labs) or Appium.
 *
 * <p>Dec 2026: opens the-internet.herokuapp.com instead of the local practice site.
 */
public class DeviceEmulationTest {

	@Test
	public void phoneSizedViewport() {
		if (DriverFactory.browser() != BrowserType.CHROME) {
			throw new SkipException("Device emulation is a Chrome feature");
		}
		ChromeOptions options = BrowserType.chromeOptions(DriverFactory.headless());
		options.setExperimentalOption("mobileEmulation", Map.of(
				"deviceMetrics", Map.of("width", 390, "height", 844, "pixelRatio", 3.0, "touch", true),
				"userAgent", "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Mobile"));

		var driver = DriverFactory.start(options);
		driver.get(Site.page("https://the-internet.herokuapp.com/", "theinternet/index.html"));

		long viewportWidth = (Long) ((JavascriptExecutor) driver).executeScript("return window.innerWidth;");
		String userAgent = (String) ((JavascriptExecutor) driver).executeScript("return navigator.userAgent;");
		assertThat(viewportWidth).isEqualTo(390L);
		assertThat(userAgent).contains("iPhone");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
