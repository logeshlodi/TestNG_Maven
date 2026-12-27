package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import framework.DriverFactory;
import framework.pages.DropdownPage;
import support.Site;

/**
 * {@code invocationCount}: run the same test several times, for example to shake out flakiness.
 *
 * <p>{@code invocationTimeOut} limits the total time of all invocations together and only means
 * something together with {@code invocationCount}. Compare {@code timeOut}, which limits each run.
 *
 * <p>Dec 2026: the drop-downs are on Selenium's own form page (see {@link DropdownPage}).
 */
public class TestNG_invocationCountExamples {

	// @Test(invocationCount = 3, invocationTimeOut = 50000)
	@Test(invocationCount = 3)
	public void dropDown() {
		DropdownPage dropdowns = new DropdownPage(DriverFactory.start()).open(Site.page("https://www.selenium.dev/selenium/web/formPage.html", "seleniumdev/formPage.html"));

		dropdowns.chooseTrainingByIndex(1).choosePrograms("Ham", "Onion gravy");

		assertThat(dropdowns.selectedTraining()).isEqualTo("Two");
		assertThat(dropdowns.selectedPrograms()).containsExactly("Ham", "Onion gravy");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
