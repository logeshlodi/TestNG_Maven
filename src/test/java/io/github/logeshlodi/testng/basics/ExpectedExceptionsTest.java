package io.github.logeshlodi.testng.basics;

import org.openqa.selenium.NoSuchElementException;
import org.testng.annotations.Test;

public class ExpectedExceptionsTest {
	
	//Excepted Exception is occur in the method then Test get Pass instead of throw failure
	@Test(expectedExceptions = NoSuchElementException.class)
	public void throwsExpectedException() {
		System.out.println("Test");
		throw new NoSuchElementException("Skip the Exception");
	}
	
}
