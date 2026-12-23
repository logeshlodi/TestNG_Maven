package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import framework.DriverFactory;
import framework.pages.LoginPage;
import support.LocalSite;

/**
 * {@code @DataProvider}: one test method, many rows of data.
 *
 * <ul>
 *   <li>{@code parallel = true} runs the rows at the same time. That is only safe because
 *       {@link DriverFactory} keeps one browser per thread.</li>
 *   <li>{@code indices = {0, 2}} runs only rows 0 and 2, handy while debugging one case.</li>
 *   <li>Each row carries the expected outcome, so valid and invalid logins share one test.</li>
 *   <li>Return {@code Object[][]}; TestNG also accepts {@code Iterator<Object[]>} for large or lazily
 *       read data (see {@code ExcelDataProviderExamples} for data from a spreadsheet).</li>
 * </ul>
 */
public class TestNG_dataProviderExamples {

	@DataProvider(name = "login", parallel = true, indices = { 0, 2 })
	// @DataProvider() also works: without a name, refer to it by the method name "getdata".
	public Object[][] getdata() {
		return new Object[][] {
				{ "user1@example.com", "secret-demo", true },
				{ "user2@example.com", "wrong-password", false },
				{ "user3@example.com", "wrong-password", false },
		};
	}

	@Test(dataProvider = "login", dataProviderClass = TestNG_dataProviderExamples.class)
	public void login(String emailID, String pass, boolean shouldSignIn) {
		LoginPage login = new LoginPage(DriverFactory.start());

		login.open(LocalSite.page("login.html")).signInAs(emailID, pass);

		assertThat(login.isSignedIn()).as("signed in as %s", emailID).isEqualTo(shouldSignIn);
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
