package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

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
public class DropdownTest extends BaseTest {

	static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

	@Test
	public void dropDown() {
		driver.get(page(FORM_PAGE, "seleniumdev/formPage.html"));

		// SelectByIndex: indexes start at zero, so 1 is the second option
		Select numberDropdown = new Select(driver.findElement(By.name("selectomatic")));
		numberDropdown.selectByIndex(1);
		assertThat(numberDropdown.getFirstSelectedOption().getText()).isEqualTo("Two");

		// SelectByVisibleText
		Select defaultDropdown = new Select(driver.findElement(By.name("select-default")));
		defaultDropdown.selectByVisibleText("Four");
		assertThat(defaultDropdown.getFirstSelectedOption().getText()).isEqualTo("Four");

		// SelectByValue: the value attribute, which can differ from the text shown
		numberDropdown.selectByValue("four");
		assertThat(numberDropdown.getFirstSelectedOption().getText()).isEqualTo("Four");

		// Get size and print the available options
		List<WebElement> options = new Select(driver.findElement(By.name("selectomatic"))).getOptions();
		System.out.println("No of Dropdown List : " + options.size());
		options.forEach(option -> System.out.println("Available Options are :  " + option.getText()));
		assertThat(options).hasSize(4);

		// Select an option using sendKeys (types the start of the option text)
		WebElement defaultDropdownElement = driver.findElement(By.name("select-default"));
		defaultDropdownElement.sendKeys("Still");
		assertThat(new Select(defaultDropdownElement).getFirstSelectedOption().getText()).startsWith("Still learning");

		// Multi-select: locate the select through one of its options
		Select breakfastMultiSelect = new Select(driver.findElement(By.xpath("//option[text()='Onion gravy']/parent::select")));
		assertThat(breakfastMultiSelect.isMultiple()).isTrue();

		// getWrappedElement(): the <select> WebElement behind the Select helper, for anything Select
		// itself can't do (attributes, size, location). Restored from the old dropDownExamples.
		WebElement wrappedSelect = breakfastMultiSelect.getWrappedElement();
		System.out.println("Wrapped Option is : " + wrappedSelect.getText());
		assertThat(wrappedSelect.getTagName()).isEqualTo("select");
		assertThat(breakfastMultiSelect.getAllSelectedOptions()).extracting(WebElement::getText)
				.as("chosen when the page opens").containsExactly("Eggs", "Sausages");
		breakfastMultiSelect.deselectAll();

		breakfastMultiSelect.selectByIndex(1);              // Ham
		breakfastMultiSelect.selectByValue("sausages");     // Sausages
		breakfastMultiSelect.selectByVisibleText("Onion gravy");
		System.out.println("First Selected Option is : " + breakfastMultiSelect.getFirstSelectedOption().getText());
		assertThat(breakfastMultiSelect.getAllSelectedOptions()).extracting(WebElement::getText)
				.containsExactly("Ham", "Sausages", "Onion gravy");

		breakfastMultiSelect.deselectByIndex(2);            // Sausages
		breakfastMultiSelect.deselectByVisibleText("Ham");
		assertThat(breakfastMultiSelect.getAllSelectedOptions()).extracting(WebElement::getText).containsExactly("Onion gravy");

		breakfastMultiSelect.deselectAll();
		assertThat(breakfastMultiSelect.getAllSelectedOptions()).isEmpty();
	}
}
