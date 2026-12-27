package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.concurrent.atomic.AtomicInteger;

import org.testng.annotations.Test;

/**
 * Two ways to rerun failed tests:
 * <ol>
 *   <li>{@code retryAnalyzer} on the {@code @Test} itself (testcase1).</li>
 *   <li>An {@code IAnnotationTransformer} listener that sets the analyzer on every test, so no test
 *       has to mention it (testcase2; see {@code TestNG_RerunFailedTestCases.xml}).</li>
 * </ol>
 * A third way is {@code target/surefire-reports/testng-failed.xml}, which TestNG writes after a run:
 * run it as a suite to repeat only what failed.
 *
 * <p>Modernized: both tests now fail twice and pass on the third attempt, like a flaky test, so the
 * retry is visible in the report and the suite stays green.
 */
public class TestNG_RerunFailedTestCasesExamples {

	private static final AtomicInteger ATTEMPTS_1 = new AtomicInteger();
	private static final AtomicInteger ATTEMPTS_2 = new AtomicInteger();

	@Test(retryAnalyzer = TestNG_RetryAnalyzerExamples.class)
	public void testcase1() {
		assertThat(ATTEMPTS_1.incrementAndGet()).as("attempt number").isGreaterThanOrEqualTo(3);
	}

	@Test // retried through TestNG_AnnotationTransformerExamples when that listener is registered
	public void testcase2() {
		assertThat(ATTEMPTS_2.incrementAndGet()).as("attempt number").isGreaterThanOrEqualTo(3);
	}
}
