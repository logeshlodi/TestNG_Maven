package TestNGBasics;

import org.testng.Assert;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class TestNG_AssertionExamples {
	
	/* Assert functions in TestNg
	 * assertAll, assertTrue, assertSame, assertEquals, assertNotEquals, assertNull,
	 * assertNotNull
	 */
	
	@Test(priority = 1)
	public void softAssert(){
		SoftAssert softAssertion= new SoftAssert();
        System.out.println("softAssert Method Was Started");
		softAssertion.assertTrue(false);
		System.out.println("softAssert Method Was Executed");
		
		softAssertion.assertEquals("Hello", "HELLO", "First soft assert failed");
		System.out.println("Soft assert success....");
		softAssertion.assertTrue("Hello".equals("hello"), "Second soft assert failed");
		softAssertion.assertTrue("Welcome".equals("Welcome"), "Third soft assert failed");
		System.out.println("*** test case two executed successfully ***");
		
		softAssertion.assertAll();
	
	}
	
	@Test(priority = 2)
	public void hardAssert(){

		System.out.println("hardAssert Method Was Started");
		Assert.assertTrue(true);
		System.out.println("hardAssert Method Was Executed");
		
		System.out.println("*** test case one started ***");
		Assert.assertEquals(5, 5, "First hard assert failed");
		System.out.println("hard assert success....");
		Assert.assertTrue("Hello".equals("hello"), "Second hard assert failed");
		System.out.println("*** test case one executed successfully ***");
	}
	

}
