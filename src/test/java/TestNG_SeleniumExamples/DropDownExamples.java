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
 *
 * <p>Dec 2026: LeafGround's old drop-down page is gone, and the drop-downs on its new page are drawn
 * by its framework, so {@link Select} can't drive them. The test now uses
 * {@code www.selenium.dev/selenium/web/formPage.html}, a page the Selenium project keeps for its own
 * tests, which has several real {@code <select>} elements and a multi-select. Its multi-select starts
 * with Eggs and Sausages chosen, so the test checks that first and clears it.
 */
public class DropDownExamples extends BaseTest {

	static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

	@Test
	public void dropDown() {
		driver.get(page(FORM_PAGE, "seleniumdev/formPage.html"));

		// SelectByIndex: indexes start at zero, so 1 is the second option
		Select dropDown1 = new Select(driver.findElement(By.name("selectomatic")));
		dropDown1.selectByIndex(1);
		assertThat(dropDown1.getFirstSelectedOption().getText()).isEqualTo("Two");

		// SelectByVisibleText
		Select dropDown2 = new Select(driver.findElement(By.name("select-default")));
		dropDown2.selectByVisibleText("Four");
		assertThat(dropDown2.getFirstSelectedOption().getText()).isEqualTo("Four");

		// SelectByValue
		Select dropDown3 = new Select(driver.findElement(By.id("redirect")));
		dropDown3.selectByValue("two");
		assertThat(dropDown3.getFirstSelectedOption().getText()).isEqualTo("Two");

		// Get size and print the available options
		List<WebElement> options = new Select(driver.findElement(By.name("selectomatic"))).getOptions();
		System.out.println("No of Dropdown List : " + options.size());
		options.forEach(option -> System.out.println("Available Options are :  " + option.getText()));
		assertThat(options).hasSize(4);

		// Select an option using sendKeys (types the start of the option text)
		WebElement dropDown4 = driver.findElement(By.name("select-default"));
		dropDown4.sendKeys("Still");
		assertThat(new Select(dropDown4).getFirstSelectedOption().getText()).startsWith("Still learning");

		// Multi-select: locate the select through one of its options
		Select select = new Select(driver.findElement(By.xpath("//option[text()='Onion gravy']/parent::select")));
		assertThat(select.isMultiple()).isTrue();
		assertThat(select.getAllSelectedOptions()).extracting(WebElement::getText)
				.as("chosen when the page opens").containsExactly("Eggs", "Sausages");
		select.deselectAll();

		select.selectByIndex(1);              // Ham
		select.selectByValue("sausages");     // Sausages
		select.selectByVisibleText("Onion gravy");
		System.out.println("First Selected Option is : " + select.getFirstSelectedOption().getText());
		assertThat(select.getAllSelectedOptions()).extracting(WebElement::getText)
				.containsExactly("Ham", "Sausages", "Onion gravy");

		select.deselectByIndex(2);            // Sausages
		select.deselectByVisibleText("Ham");
		assertThat(select.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Onion gravy");

		select.deselectAll();
		assertThat(select.getAllSelectedOptions()).isEmpty();
	}
}
