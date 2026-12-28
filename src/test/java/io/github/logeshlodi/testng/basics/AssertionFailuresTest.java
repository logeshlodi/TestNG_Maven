package io.github.logeshlodi.testng.basics;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

/**
 * Hard and soft assertions that really FAIL, so you can see in the console and in the report how
 * each one fails. This is the original assertion lesson as it was before December 2026
 * ({@code TestNGBasics.TestNG_AssertionExamples}), restored next to {@link AssertionTest}, which
 * checks the same behaviour without failing so it can run in CI.
 *
 * <p>What to look for after running {@code suites/learning-failures.xml}:
 * <ul>
 *   <li>{@code softAssert}: every print line appears, because a soft assert only records the failure;
 *       {@code assertAll()} at the end then fails the test with all three messages in one error.</li>
 *   <li>{@code hardAssert}: the print after the failed {@code Assert.assertTrue} never appears,
 *       because a hard assert stops the test at once.</li>
 * </ul>
 *
 * <p>Assert functions in TestNG: assertAll, assertTrue, assertSame, assertEquals, assertNotEquals,
 * assertNull, assertNotNull.
 */
@SuppressWarnings("deprecation")
public class AssertionFailuresTest {

	@Test(priority = 1)
	public void softAssert() {
		SoftAssert softAssertion = new SoftAssert();
		System.out.println("softAssert Method Was Started");
		softAssertion.assertTrue(false);
		System.out.println("softAssert Method Was Executed");

		softAssertion.assertEquals("Hello", "HELLO", "First soft assert failed");
		System.out.println("Soft assert success....");
		softAssertion.assertTrue("Hello".equals("hello"), "Second soft assert failed");
		softAssertion.assertTrue("Welcome".equals("Welcome"), "Third soft assert passed");
		System.out.println("*** test case two executed successfully ***");

		softAssertion.assertAll();
	}

	@Test(priority = 2)
	public void hardAssert() {
		System.out.println("hardAssert Method Was Started");
		Assert.assertTrue(true);
		System.out.println("hardAssert Method Was Executed");

		System.out.println("*** test case one started ***");
		Assert.assertEquals(5, 5, "First hard assert passed");
		System.out.println("hard assert success....");
		Assert.assertTrue("Hello".equals("hello"), "Second hard assert failed");
		System.out.println("*** test case one executed successfully ***"); // never printed
	}
}
