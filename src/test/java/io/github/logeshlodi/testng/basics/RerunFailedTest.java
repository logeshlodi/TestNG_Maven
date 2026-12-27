package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.Test;

/**
 * Two ways to rerun failed tests:
 * <ol>
 *   <li>{@code retryAnalyzer} on the {@code @Test} itself ({@code retryWithAnalyzer}).</li>
 *   <li>An {@code IAnnotationTransformer} listener that sets the analyzer on every test, so no test
 *       has to mention it ({@code retryWithTransformer}; see {@code rerun-failed-tests.xml}).</li>
 * </ol>
 * A third way is {@code target/surefire-reports/testng-failed.xml}, which TestNG writes after a run:
 * run it as a suite to repeat only what failed.
 *
 * <p>Modernized: both tests now fail twice and pass on the third attempt, like a flaky test, so the
 * retry is visible in the report and the suite stays green.
 */
public class RerunFailedTest {

	private static final AtomicInteger ANALYZER_ATTEMPTS = new AtomicInteger();
	private static final AtomicInteger TRANSFORMER_ATTEMPTS = new AtomicInteger();

	@Test(retryAnalyzer = RetryAnalyzer.class)
	public void retryWithAnalyzer() {
		assertThat(ANALYZER_ATTEMPTS.incrementAndGet()).as("attempt number").isGreaterThanOrEqualTo(3);
	}

	@Test // retried through RetryAnnotationTransformer when that listener is registered
	public void retryWithTransformer() {
		assertThat(TRANSFORMER_ATTEMPTS.incrementAndGet()).as("attempt number").isGreaterThanOrEqualTo(3);
	}
}
