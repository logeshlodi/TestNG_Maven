package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.framework.pages.LoginPage;
import io.github.logeshlodi.testng.support.Site;

/**
 * {@code @DataProvider}: one test method, many rows of data.
 *
 * <ul>
 *   <li>{@code parallel = true} runs the rows at the same time. That is only safe because
 *       {@link DriverFactory} keeps one browser per thread.</li>
 *   <li>{@code indices = {0, 2}} runs only rows 0 and 2, handy while debugging one case.</li>
 *   <li>Each row carries the expected outcome, so valid and invalid logins share one test.</li>
 *   <li>Return {@code Object[][]}; TestNG also accepts {@code Iterator<Object[]>} for large or lazily
 *       read data (see {@code ExcelDataProviderTest} for data from a spreadsheet).</li>
 * </ul>
 *
 * <p>Dec 2026: signs in on the-internet.herokuapp.com/login (see {@link LoginPage}) with its
 * published demo login, {@code tomsmith} / {@code SuperSecretPassword!}, instead of a page that
 * only existed in the local practice site.
 */
public class DataProviderTest {

	@DataProvider(name = "login", parallel = true, indices = { 0, 2 })
	// @DataProvider() also works: without a name, refer to it by the method name "loginRows".
	public Object[][] loginRows() {
		return new Object[][] {
				{ "tomsmith", "SuperSecretPassword!", true },
				{ "tomsmith", "wrong-password", false },
				{ "learner", "wrong-password", false },
		};
	}

	@Test(dataProvider = "login", dataProviderClass = DataProviderTest.class)
	public void login(String username, String password, boolean shouldSignIn) {
		LoginPage loginPage = new LoginPage(DriverFactory.start());

		loginPage.open(Site.page("https://the-internet.herokuapp.com/login", "theinternet/login.html")).signInAs(username, password);

		assertThat(loginPage.isSignedIn()).as("signed in as %s", username).isEqualTo(shouldSignIn);
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
