package TestNGBasics;

import org.openqa.selenium.NoSuchElementException;
import org.testng.annotations.Test;

public class TestNG_ExpectedExceptionsExamples {
	
	//Excepted Exception is occur in the method then Test get Pass instead of throw failure
	@Test(expectedExceptions = NoSuchElementException.class)
	public void test() {
		System.out.println("Test");
		throw new NoSuchElementException("Skip the Exception");
	}
	
}
