package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import framework.DriverFactory;
import framework.pages.DropdownPage;
import support.LocalSite;

/**
 * {@code invocationCount}: run the same test several times, for example to shake out flakiness.
 *
 * <p>{@code invocationTimeOut} limits the total time of all invocations together and only means
 * something together with {@code invocationCount}. Compare {@code timeOut}, which limits each run.
 */
public class TestNG_invocationCountExamples {

	// @Test(invocationCount = 3, invocationTimeOut = 50000)
	@Test(invocationCount = 3)
	public void dropDown() {
		DropdownPage dropdowns = new DropdownPage(DriverFactory.start()).open(LocalSite.page("dropdown.html"));

		dropdowns.chooseTrainingByIndex(1).choosePrograms("Selenium", "Loadrunner");

		assertThat(dropdowns.selectedTraining()).isEqualTo("Selenium");
		assertThat(dropdowns.selectedPrograms()).containsExactly("Selenium", "Loadrunner");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
