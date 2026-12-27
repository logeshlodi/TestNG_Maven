package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import framework.BrowserType;
import framework.DriverFactory;
import framework.pages.LoginPage;
import support.Site;

/**
 * {@code @Parameters}: values come from the suite XML ({@code TestNG_Parameters.xml}), so the same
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
public class TestNG_ParametersExamples {

	@Parameters({ "username", "password", "browser" })
	@Test
	public void params(@Optional("tomsmith") String username, @Optional("SuperSecretPassword!") String pass,
			@Optional("chrome") String browser) {

		BrowserType type = BrowserType.from(browser);
		LoginPage login = new LoginPage(DriverFactory.start(type.options(DriverFactory.headless())));

		login.open(Site.page("https://the-internet.herokuapp.com/login", "theinternet/login.html")).signInAs(username, pass);

		assertThat(login.message()).isEqualTo("You logged into a secure area!");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
