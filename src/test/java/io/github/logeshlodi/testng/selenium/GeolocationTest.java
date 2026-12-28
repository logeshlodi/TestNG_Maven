package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chromium.HasCdp;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Geolocation: make the browser report a position you choose. Chrome and Edge take it through the
 * DevTools protocol ({@link HasCdp}): grant the permission, so no "allow location?" prompt blocks
 * the test, then set the position. Other browsers (and browsers on a Grid) get a small JavaScript
 * stand-in for {@code navigator.geolocation}, which tests the page the same way.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/geolocation ("Where am
 * I?" shows #lat-value and #long-value).
 */
public class GeolocationTest extends BaseTest {

	private static final double LATITUDE = 51.5072;
	private static final double LONGITUDE = -0.1276;

	@Test
	public void pageShowsTheFakedPosition() {
		driver.get(page("https://the-internet.herokuapp.com/geolocation", "theinternet/geolocation.html"));
		if (driver instanceof HasCdp devTools) {
			devTools.executeCdpCommand("Browser.grantPermissions", Map.of("permissions", List.of("geolocation")));
			devTools.executeCdpCommand("Emulation.setGeolocationOverride",
					Map.of("latitude", LATITUDE, "longitude", LONGITUDE, "accuracy", 100));
		} else {
			((JavascriptExecutor) driver).executeScript(
					"const position = { coords: { latitude: arguments[0], longitude: arguments[1], accuracy: 100 } };"
							+ "navigator.geolocation.getCurrentPosition = function (success) { success(position); };",
					LATITUDE, LONGITUDE);
		}

		driver.findElement(By.xpath("//button[normalize-space()='Where am I?']")).click();
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("lat-value"))).getText()).isEqualTo("51.5072");
		assertThat(driver.findElement(By.id("long-value")).getText()).isEqualTo("-0.1276");
	}
}
