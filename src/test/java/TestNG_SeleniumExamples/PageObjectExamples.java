package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Test;

import framework.pages.DropdownPage;
import framework.pages.LoginPage;
import support.BaseTest;

/**
 * The same checks as the earlier examples, written with page objects. Compare with
 * {@code DropDownExamples}: no locators here, and each line says what the user does.
 */
public class PageObjectExamples extends BaseTest {

	@Test
	public void signInWithPageObject() {
		LoginPage login = new LoginPage(driver).open(page("login.html")).signInAs("learner@example.com", "secret-demo");
		assertThat(login.isSignedIn()).isTrue();
	}

	@Test
	public void wrongPasswordShowsError() {
		LoginPage login = new LoginPage(driver).open(page("login.html")).signInAs("learner@example.com", "nope");
		assertThat(login.message()).isEqualTo("Invalid email or password");
	}

	@Test
	public void chooseProgramsWithPageObject() {
		DropdownPage dropdowns = new DropdownPage(driver).open(page("dropdown.html"))
				.choosePrograms("Appium", "UFT/QTP");
		assertThat(dropdowns.selectedPrograms()).containsExactly("Appium", "UFT/QTP");
	}
}
