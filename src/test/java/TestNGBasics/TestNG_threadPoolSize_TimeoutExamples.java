package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import framework.DriverFactory;
import framework.pages.DropdownPage;
import support.LocalSite;

/**
 * {@code threadPoolSize}: run the invocations of one test in parallel, here 3 runs on 2 threads.
 * {@code timeOut}: fail a single run that takes longer than the limit (milliseconds).
 *
 * <p>Parallel runs need one browser per thread; {@link DriverFactory} keeps it in a ThreadLocal.
 *
 * <p>Watch out: with {@code timeOut} TestNG runs the test body on a separate thread, so a ThreadLocal
 * browser started inside the test is invisible to {@code @AfterMethod}. That is why the timeout
 * example below has no browser.
 */
public class TestNG_threadPoolSize_TimeoutExamples {

	// @Test(invocationCount = 3, invocationTimeOut = 50000, threadPoolSize = 3)
	// Laptop variant: @Test(invocationCount = 3, threadPoolSize = 4). A pool bigger than the number of
	// runs starts all 3 browsers at once and leaves one thread idle; with 2 threads the third run waits
	// for a free thread, which is easier to see in the "Running on thread" lines. Try both.
	@Test(invocationCount = 3, threadPoolSize = 2)
	public void dropDown() {
		DropdownPage dropdowns = new DropdownPage(DriverFactory.start()).open(LocalSite.page("dropdown.html"));
		System.out.println("Running on thread " + Thread.currentThread().getName());

		dropdowns.chooseTrainingByIndex(2);

		assertThat(dropdowns.selectedTraining()).isEqualTo("Appium");
	}

	@Test(timeOut = 2000)
	public void finishesWithinTwoSeconds() throws InterruptedException {
		Thread.sleep(100); // a run longer than 2000 ms would fail with ThreadTimeoutException
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		DriverFactory.quit();
	}
}
