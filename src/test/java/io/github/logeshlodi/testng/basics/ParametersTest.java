package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.framework.pages.LoginPage;
import io.github.logeshlodi.testng.support.Site;

/**
 * {@code @Parameters}: values come from the suite XML ({@code parameters.xml}), so the same
 * test runs once per {@code <test>} block, here once in Chrome and once in Firefox.
 *
 * <p>{@code @Optional} supplies a default when the test runs without the XML (for example from the
 * IDE). Modernized: the browser starts through {@link DriverFactory} instead of a switch with a
 * NullPointerException for unknown names, and the test asserts the result.
 *
 * <p>Dec 2026: signs in on the-internet.herokuapp.com/login with the demo login that page prints
 * for everyone ({@code tomsmith} / {@code SuperSecretPassword!}); the parameter {@code emailId}
 * became {@code username}. It used to open a page that only existed in the local practice site.
 */
public class ParametersTest {

	@Parameters({ "username", "password", "browser" })
	@Test
	public void signInWithSuiteParameters(@Optional("tomsmith") String username, @Optional("SuperSecretPassword!") String password,
			@Optional("chrome") String browser) {

		BrowserType browserType = BrowserType.from(browser);
		LoginPage loginPage = new LoginPage(DriverFactory.start(browserType.options(DriverFactory.headless())));

		loginPage.open(Site.page("https://the-internet.herokuapp.com/login", "theinternet/login.html")).signInAs(username, password);

		assertThat(loginPage.message()).isEqualTo("You logged into a secure area!");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
