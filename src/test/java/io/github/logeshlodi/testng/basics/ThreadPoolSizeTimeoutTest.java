package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.framework.pages.DropdownPage;
import io.github.logeshlodi.testng.support.Site;

/**
 * {@code threadPoolSize}: run the invocations of one test in parallel, here 3 runs on 2 threads
 * (default) and on 4 threads (the laptop variant).
 * {@code timeOut}: fail a single run that takes longer than the limit (milliseconds).
 *
 * <p>Parallel runs need one browser per thread; {@link DriverFactory} keeps it in a ThreadLocal.
 *
 * <p>Watch out: with {@code timeOut} TestNG runs the test body on a separate thread, so a ThreadLocal
 * browser started inside the test is invisible to {@code @AfterMethod}. That is why the timeout
 * example below has no browser.
 *
 * <p>Dec 2026: the drop-down is on Selenium's own form page (see {@link DropdownPage}); the third
 * option there is "Four".
 */
public class ThreadPoolSizeTimeoutTest {

	/** Thread names seen by each pool, checked by {@link #poolSizeLimitsTheThreads()}. */
	private final Set<String> twoThreadPool = ConcurrentHashMap.newKeySet();
	private final Set<String> fourThreadPool = ConcurrentHashMap.newKeySet();

	// @Test(invocationCount = 3, invocationTimeOut = 50000, threadPoolSize = 3)
	// Default: 3 runs on 2 threads, so the third run waits for a free thread.
	@Test(invocationCount = 3, threadPoolSize = 2)
	public void dropDown() {
		chooseFour(twoThreadPool);
	}

	/**
	 * Laptop variant: {@code threadPoolSize = 4}. A pool bigger than the number of runs starts all
	 * 3 browsers at once and leaves one thread idle. Compare the "Running on thread" lines of the two.
	 */
	@Test(invocationCount = 3, threadPoolSize = 4)
	public void dropDownOnFourThreads() {
		chooseFour(fourThreadPool);
	}

	/** The pool size is the most threads the runs can use: 2 for the default, 3 (one per run) for 4. */
	@Test(dependsOnMethods = {"dropDown", "dropDownOnFourThreads"})
	public void poolSizeLimitsTheThreads() {
		System.out.println("threadPoolSize = 2 used " + twoThreadPool + ", threadPoolSize = 4 used " + fourThreadPool);
		assertThat(twoThreadPool).hasSizeBetween(1, 2);
		assertThat(fourThreadPool).hasSize(3);
	}

	private void chooseFour(Set<String> threadsSeen) {
		threadsSeen.add(Thread.currentThread().getName());
		DropdownPage dropdownPage = new DropdownPage(DriverFactory.start()).open(Site.page("https://www.selenium.dev/selenium/web/formPage.html", "seleniumdev/formPage.html"));
		System.out.println("Running on thread " + Thread.currentThread().getName());

		dropdownPage.chooseTrainingByIndex(2);

		assertThat(dropdownPage.selectedTraining()).isEqualTo("Four");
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
