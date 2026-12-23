package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Every way to work with a {@code <select>}: by index, visible text and value, counting options,
 * sendKeys, and multi-select with deselect.
 */
public class DropDownExamples extends BaseTest {

	@Test
	public void dropDown() {
		driver.get(page("dropdown.html"));

		// SelectByIndex
		Select dropDown1 = new Select(driver.findElement(By.id("dropdown1")));
		dropDown1.selectByIndex(1);
		assertThat(dropDown1.getFirstSelectedOption().getText()).isEqualTo("Selenium");

		// SelectByVisibleText
		Select dropDown2 = new Select(driver.findElement(By.name("dropdown2")));
		dropDown2.selectByVisibleText("Appium");

		// SelectByValue
		Select dropDown3 = new Select(driver.findElement(By.id("dropdown3")));
		dropDown3.selectByValue("4");
		assertThat(dropDown3.getFirstSelectedOption().getText()).isEqualTo("Loadrunner");

		// Get size and print the available options
		List<WebElement> options = new Select(driver.findElement(By.className("dropdown"))).getOptions();
		System.out.println("No of Dropdown List : " + options.size());
		options.forEach(option -> System.out.println("Available Options are :  " + option.getText()));
		assertThat(options).hasSize(5);

		// Select an option using sendKeys (types the start of the option text)
		WebElement dropDown4 = driver.findElement(By.xpath("//*[contains(text(),'sendKeys')]/parent::select"));
		dropDown4.sendKeys("UFT");
		assertThat(new Select(dropDown4).getFirstSelectedOption().getText()).isEqualTo("UFT/QTP");

		// Multi-select: locate the select through its first option's text
		Select select = new Select(
				driver.findElement(By.xpath("//*[contains(text(),'Select your programs')]/parent::select")));
		assertThat(select.isMultiple()).isTrue();

		select.selectByIndex(1);              // Selenium
		select.selectByValue("2");            // Appium
		select.selectByVisibleText("Loadrunner");
		System.out.println("First Selected Option is : " + select.getFirstSelectedOption().getText());
		assertThat(select.getAllSelectedOptions()).extracting(WebElement::getText)
				.containsExactly("Selenium", "Appium", "Loadrunner");

		select.deselectByIndex(2);            // Appium
		select.deselectByVisibleText("Selenium");
		assertThat(select.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Loadrunner");

		select.deselectAll();
		assertThat(select.getAllSelectedOptions()).isEmpty();
	}
}
