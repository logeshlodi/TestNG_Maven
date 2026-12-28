package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.Cookie;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Cookies through {@code driver.manage()}, and the browser's local and session storage through
 * JavaScript. Both belong to the site that is open, so open a page of that site first. Tests use
 * this to log in without the login form, or to start from a known state.
 *
 * <p>Dec 2026: new example (coverage round), on the home page of the-internet.herokuapp.com.
 */
public class CookiesAndStorageTest extends BaseTest {

	private static final String HOME = "https://the-internet.herokuapp.com/";

	@Test
	public void addReadAndDeleteCookies() {
		driver.get(page(HOME, "theinternet/index.html"));
		driver.manage().addCookie(new Cookie("lesson", "cookies"));
		assertThat(driver.manage().getCookieNamed("lesson").getValue()).isEqualTo("cookies");

		driver.navigate().refresh();   // the browser keeps it, and sends it with every request
		assertThat(driver.manage().getCookieNamed("lesson")).isNotNull();

		driver.manage().deleteCookieNamed("lesson");
		assertThat(driver.manage().getCookieNamed("lesson")).isNull();
		driver.manage().deleteAllCookies();
		assertThat(driver.manage().getCookies()).isEmpty();
	}

	@Test
	public void localAndSessionStorage() {
		driver.get(page(HOME, "theinternet/index.html"));
		JavascriptExecutor javascript = (JavascriptExecutor) driver;
		javascript.executeScript("localStorage.setItem('theme', 'dark'); sessionStorage.setItem('step', '2');");

		driver.navigate().refresh();   // both survive a reload of the same tab
		assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isEqualTo("dark");
		assertThat(javascript.executeScript("return sessionStorage.getItem('step');")).isEqualTo("2");

		javascript.executeScript("localStorage.clear(); sessionStorage.clear();");
		assertThat(javascript.executeScript("return localStorage.getItem('theme');")).isNull();
	}
}
