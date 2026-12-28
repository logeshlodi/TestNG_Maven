package io.github.logeshlodi.testng.basics;

import org.openqa.selenium.NoSuchElementException;
import org.testng.annotations.Test;

/**
 * {@code enabled = false} switches a test off; {@code alwaysRun = true} on a dependent test runs it
 * even when the method it depends on failed. login() fails ON PURPOSE to show this, so this class
 * lives in {@code learning-failures.xml}, not in the CI suites that must pass (CI runs it on its own
 * and checks that exactly this test fails).
 */
public class AlwaysRunEnabledTest {
	
	//@Test(enabled = false )//Execution not happens if enabled is false
	@Test(alwaysRun = true , enabled = false) //Suppressed the alwaysRun and not executes this Test
	public void signUp()
	{
		System.out.println("SignUp");
	}
	
	@Test(description = "Login through this application")//Description used for more readable
	public void login()
	{
		System.out.println("Login");
		throw new NoSuchElementException("Login Exception");
	}
	
	// An old version used "TestNGBasics.TestNG_alwaysRunEnabedExamples.login", with a typo in the
	// class name; a method in the same class is referenced by its name alone.
	//@Test(dependsOnMethods = "login") //Skip this Test, if Depends Method is Failured
	@Test(dependsOnMethods = "login", alwaysRun = true) //Run this Test, even if Depends Method is Failured
	public void selectProduct()
	{
		System.out.println("Select the Product");
	}
	
	@Test(alwaysRun = false)//alwaysRun only matters for dependencies; an independent test always runs
	public void logOut()
	{
		System.out.println("LogOut");
	}

}
