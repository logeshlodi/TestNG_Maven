package io.github.logeshlodi.testng.interview;

import org.testng.annotations.BeforeSuite;
import org.testng.annotations.Test;

public class ExecutionOrderQuizTest {
	@BeforeSuite
	void beforeSuite() {
		System.out.println("3. suite");
	}
	
	static {
		System.out.println("1. static");
	}
	
	public ExecutionOrderQuizTest() {
		System.out.println("2. constructor");
	}
	
	@Test
	void testMethod() {
		System.out.println("4. test");
	}
	

}
