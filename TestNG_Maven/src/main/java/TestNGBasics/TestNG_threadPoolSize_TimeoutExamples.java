package TestNGBasics;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

public class TestNG_threadPoolSize_TimeoutExamples {

	/*
	 * ThreadPoolSize works like Parallel execution at same time
	 * TimeOut except to run the test in expected time otherwise ThreadTimeOutOccurs it wills without InvocationCount
	 */	
	//@Test(invocationCount = 3 , invocationTimeOut = 50000 , threadPoolSize = 3) 
	//@Test(timeOut = 2000)
	@Test(invocationCount = 3 , threadPoolSize = 2)
	public void dropDown() {

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/Dropdown.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

		// SelectByIndex
		Select dropDown1 = new Select(driver.findElement(By.id("dropdown1")));
		dropDown1.selectByIndex(1);

		// SelectByVisibleText
		Select dropDown2 = new Select(driver.findElement(By.name("dropdown2")));
		dropDown2.selectByVisibleText("Appium");

		// SelectByValue
		Select dropDown3 = new Select(driver.findElement(By.id("dropdown3")));
		dropDown3.selectByValue("4");

		// Get SIze and Print the available options in dropdown list
		Select dropDown = new Select(driver.findElement(By.className("dropdown")));

		List<WebElement> GetNoOfOptions = dropDown.getOptions();
		int NoOfDropdownList = GetNoOfOptions.size();
		System.out.println("No of Dropdown List : " + NoOfDropdownList);
		{
			for (WebElement options : GetNoOfOptions) {

				System.out.println("Available Options are :  " + options.getText());

			}

		}

		// Select Options using SendKeys
		WebElement dropDown4 = driver.findElement(By.xpath("//*[contains(text(),'sendKeys')]/parent::select"));
		dropDown4.sendKeys("UFT");

		// Selecting the multi-select element by locating its xpath
		Select select = new Select(
				driver.findElement(By.xpath("//*[contains(text(),'Select your programs')]/parent::select")));

		List<WebElement> options = select.getOptions();

		for (WebElement option : options)
			System.out.println("Multi-Select DropDownList Options are : "+option.getText());

		// Using isMultiple() method to verify if the element is multi-select, if yes go onto next steps else eit
		if (select.isMultiple()) {

			// Selecting option as 'Selenium'-- ByIndex
			select.selectByIndex(1);

			// Selecting the option as 'Appium'-- ByValue
			select.selectByValue("2");

			// Selecting the option by text 'Loadrunner'
			select.selectByVisibleText("Loadrunner");		

			//Wrapped Elements
			WebElement wrappedOption = select.getWrappedElement();
			System.out.println("Wrapped Option is : "+wrappedOption.getText());

			WebElement firstSelectedOption = select.getFirstSelectedOption();
			System.out.println("First Selected Option is : "+firstSelectedOption.getText());

			// Get the list of selected options
			System.out.println("The selected values in the dropdown options are --------------------------------");			

			List<WebElement> selectedOptions = select.getAllSelectedOptions();

			for (WebElement selectedOption : selectedOptions)
				System.out.println(selectedOption.getText());

			// Deselect the value "Appium" by Index
			select.deselectByIndex(2);

			// Deselect the value "Selenium" by visible text
			select.deselectByVisibleText("Selenium");

			// Validate that both the values are deselected
			System.out.println("The selected values after deselect in the dropdown options are --------------------------------");

			List<WebElement> selectedOptionsAfterDeselect = select.getAllSelectedOptions();

			for (WebElement selectedOptionAfterDeselect : selectedOptionsAfterDeselect)
				System.out.println(selectedOptionAfterDeselect.getText());

			// Step#8- Deselect all values
			select.deselectAll();

		}

		driver.quit();

	}


}
