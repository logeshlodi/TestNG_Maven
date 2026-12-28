package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * HTTP basic authentication: the browser's own login pop-up is not part of the page, so Selenium
 * can't type into it. Put the login in the address instead ({@code https://user:password@host/...});
 * the browser sends it when the site asks. A login form that IS part of the page is in
 * {@link PageObjectTest}.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/basic_auth with the
 * demo login the site prints for everyone (admin / admin). The local copy asks for the same login.
 */
public class BasicAuthTest extends BaseTest {

	@Test
	public void loginThroughTheAddress() {
		String address = page("https://the-internet.herokuapp.com/basic_auth", "theinternet/basic_auth.html");
		driver.get(address.replaceFirst("://", "://admin:admin@"));

		assertThat(driver.findElement(By.tagName("h3")).getText()).isEqualTo("Basic Auth");
		assertThat(driver.findElement(By.cssSelector(".example p")).getText())
				.startsWith("Congratulations! You must have the proper credentials.");
	}
}
