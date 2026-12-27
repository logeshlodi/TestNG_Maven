package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import framework.pages.DropdownPage;
import framework.pages.LoginPage;
import support.BaseTest;

/**
 * The same checks as the earlier examples, written with page objects. Compare with
 * {@code DropDownExamples}: no locators here, and each line says what the user does.
 *
 * <p>Dec 2026: signs in on the-internet.herokuapp.com/login with the demo login that page prints
 * ({@code tomsmith} / {@code SuperSecretPassword!}), and chooses from the multi-select on
 * Selenium's form page; both used to exist only in the local practice site.
 */
public class PageObjectExamples extends BaseTest {

	static final String LOGIN_PAGE = "https://the-internet.herokuapp.com/login";

	@Test
	public void signInWithPageObject() {
		LoginPage login = new LoginPage(driver).open(page(LOGIN_PAGE, "theinternet/login.html"))
				.signInAs("tomsmith", "SuperSecretPassword!");
		assertThat(login.isSignedIn()).isTrue();
	}

	@Test
	public void wrongPasswordShowsError() {
		LoginPage login = new LoginPage(driver).open(page(LOGIN_PAGE, "theinternet/login.html"))
				.signInAs("tomsmith", "nope");
		assertThat(login.message()).isEqualTo("Your password is invalid!");
	}

	@Test
	public void chooseProgramsWithPageObject() {
		DropdownPage dropdowns = new DropdownPage(driver).open(page(DropDownExamples.FORM_PAGE, "seleniumdev/formPage.html"))
				.choosePrograms("Ham", "Onion gravy");
		assertThat(dropdowns.selectedPrograms()).containsExactly("Ham", "Onion gravy");
	}
}
