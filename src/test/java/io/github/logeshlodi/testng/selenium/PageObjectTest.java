package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.pages.DropdownPage;
import io.github.logeshlodi.testng.framework.pages.LoginPage;
import io.github.logeshlodi.testng.support.BaseTest;

/**
 * The same checks as the earlier examples, written with page objects. Compare with
 * {@code DropdownTest}: no locators here, and each line says what the user does.
 *
 * <p>Dec 2026: signs in on the-internet.herokuapp.com/login with the demo login that page prints
 * ({@code tomsmith} / {@code SuperSecretPassword!}), and chooses from the multi-select on
 * Selenium's form page; both used to exist only in the local practice site.
 */
public class PageObjectTest extends BaseTest {

	static final String LOGIN_PAGE = "https://the-internet.herokuapp.com/login";

	@Test
	public void signInWithPageObject() {
		LoginPage loginPage = new LoginPage(driver).open(page(LOGIN_PAGE, "theinternet/login.html"))
				.signInAs("tomsmith", "SuperSecretPassword!");
		assertThat(loginPage.isSignedIn()).isTrue();
	}

	@Test
	public void wrongPasswordShowsError() {
		LoginPage loginPage = new LoginPage(driver).open(page(LOGIN_PAGE, "theinternet/login.html"))
				.signInAs("tomsmith", "nope");
		assertThat(loginPage.message()).isEqualTo("Your password is invalid!");
	}

	@Test
	public void chooseProgramsWithPageObject() {
		DropdownPage dropdownPage = new DropdownPage(driver).open(page(DropdownTest.FORM_PAGE, "seleniumdev/formPage.html"))
				.choosePrograms("Ham", "Onion gravy");
		assertThat(dropdownPage.selectedPrograms()).containsExactly("Ham", "Onion gravy");
	}
}
