package TestNGBasics;

import org.openqa.selenium.NoSuchElementException;
import org.testng.annotations.Test;

public class TestNG_alwaysRunEnabledExamples {
	
	//@Test(enabled = false ) //Execution not happens if enabled is false
	@Test(alwaysRun = true , enabled = false) //Suppressed the alwaysRun and not executes this Test
	public void signUp()
	{
		System.out.println("SignUp");
	}
	
	@Test(description = "Login through this application") //Description used for more readable
	public void login()
	{
		System.out.println("Login");
		throw new NoSuchElementException("Login Exception");
	}
	
	//@Test(dependsOnMethods = "TestNGBasics.TestNG_alwaysRunEnabledExamples.login") //Skip this Test, if Depends Method is Failured
	@Test(dependsOnMethods = "TestNGBasics.TestNG_alwaysRunEnabledExamples.login", alwaysRun = true) //Run this Test, even if Depends Method is Failured
	public void selectProduct()
	{
		System.out.println("Select the Product");
	}
	
	@Test(alwaysRun = false) //Always run the test eventhough alwaysRun attribute is false or true
	public void logOut()
	{
		System.out.println("LogOut");
	}

}
