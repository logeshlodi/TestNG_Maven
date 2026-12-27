package TestNGBasics;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.assertj.core.api.SoftAssertions;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * Hard vs soft assertions, first with TestNG's own classes, then with AssertJ.
 *
 * <ul>
 *   <li><b>Hard assert</b> stops the test at the first failure.</li>
 *   <li><b>Soft assert</b> records failures and reports them all at {@code assertAll()}, so one run
 *       shows every broken field on a form. Forgetting {@code assertAll()} silently passes the test.</li>
 * </ul>
 *
 * <p>Why the change: TestNG 7.13 deprecated {@code org.testng.Assert} and asks projects to use a
 * dedicated assertion library; AssertJ is the usual choice (fluent, readable failure messages).
 * The TestNG versions stay here because existing frameworks and interviews still use them.
 *
 * <p>The old version failed on purpose. These tests pass by asserting that the failures happen,
 * so they can run in CI. {@code learning-failures.xml} has examples that really fail.
 */
@SuppressWarnings("deprecation")
public class TestNG_AssertionExamples {

	@Test(priority = 1)
	public void softAssertCollectsEveryFailure() {
		SoftAssert softAssertion = new SoftAssert();
		softAssertion.assertEquals("Hello", "HELLO", "First soft assert failed");
		softAssertion.assertTrue("Hello".equals("hello"), "Second soft assert failed");
		softAssertion.assertTrue("Welcome".equals("Welcome"), "Third soft assert passed");
		System.out.println("Still running after two failed soft asserts");

		// assertAll() throws one AssertionError that lists both failures.
		assertThatThrownBy(softAssertion::assertAll)
				.isInstanceOf(AssertionError.class)
				.hasMessageContaining("First soft assert failed")
				.hasMessageContaining("Second soft assert failed");
	}

	@Test(priority = 2)
	public void hardAssertStopsAtFirstFailure() {
		StringBuilder reached = new StringBuilder();

		assertThatThrownBy(() -> {
			Assert.assertEquals(5, 5, "First hard assert passed");
			reached.append("after-first;");
			Assert.assertTrue("Hello".equals("hello"), "Second hard assert failed");
			reached.append("after-second;"); // never runs
		}).isInstanceOf(AssertionError.class).hasMessageContaining("Second hard assert failed");

		assertThat(reached).hasToString("after-first;");
	}

	@Test(priority = 3)
	public void assertJHardAndSoft() {
		// Hard, fluent, with a description that shows up in the failure message.
		assertThat("Welcome").as("greeting").isEqualTo("Welcome").startsWith("Wel");

		// Soft: collect failures, then check them all.
		SoftAssertions softly = new SoftAssertions();
		softly.assertThat("Hello").isEqualTo("HELLO");
		softly.assertThat(10).isBetween(1, 5);
		assertThat(softly.errorsCollected()).hasSize(2);
	}
}
