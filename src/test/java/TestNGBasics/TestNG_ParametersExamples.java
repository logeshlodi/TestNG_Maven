package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Optional;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

import framework.BrowserType;
import framework.DriverFactory;
import framework.pages.LoginPage;
import support.LocalSite;

/**
 * {@code @Parameters}: values come from the suite XML ({@code TestNG_Parameters.xml}), so the same
 * test runs once per {@code <test>} block, here once in Chrome and once in Firefox.
 *
 * <p>{@code @Optional} supplies a default when the test runs without the XML (for example from the
 * IDE). Modernized: the practice site replaces letcode.in, the browser starts through
 * {@link DriverFactory} instead of a switch with a NullPointerException for unknown names, and the
 * test asserts the result.
 */
public class TestNG_ParametersExamples {

	@Parameters({ "emailId", "password", "browser" })
	@Test
	public void params(@Optional("learner@example.com") String emailID, @Optional("secret-demo") String pass,
			@Optional("chrome") String browser) {

		BrowserType type = BrowserType.from(browser);
		LoginPage login = new LoginPage(DriverFactory.start(type.options(DriverFactory.headless())));

		login.open(LocalSite.page("login.html")).signInAs(emailID, pass);

		assertThat(login.message()).isEqualTo("Welcome, " + emailID);
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
