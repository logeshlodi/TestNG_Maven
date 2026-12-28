package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Check boxes, radio buttons and text areas: read the state with {@code isSelected()} and
 * {@code isEnabled()}, change it with {@code click()}, and read a text area's text from its
 * {@code value} property (its {@code getText()} is the text it started with).
 *
 * <p>Dec 2026: new example (coverage round), on {@code www.selenium.dev/selenium/web/formPage.html},
 * the page the Selenium project keeps for its own tests (the same page as {@link DropdownTest}).
 * The local copy now has the page's check boxes, radio buttons and text areas too.
 */
public class FormControlsTest extends BaseTest {

	static final String FORM_PAGE = "https://www.selenium.dev/selenium/web/formPage.html";

	@Test
	public void checkboxes() {
		driver.get(page(FORM_PAGE, "seleniumdev/formPage.html"));
		WebElement unchecked = driver.findElement(By.id("checky"));
		WebElement checked = driver.findElement(By.id("checkedchecky"));

		assertThat(unchecked.isSelected()).isFalse();
		assertThat(checked.isSelected()).isTrue();
		unchecked.click();   // a click toggles a check box
		checked.click();
		assertThat(unchecked.isSelected()).isTrue();
		assertThat(checked.isSelected()).isFalse();

		// A disabled box can't be changed by a user, so check it before clicking.
		assertThat(driver.findElement(By.id("disabledchecky")).isEnabled()).isFalse();
	}

	@Test
	public void radioButtons() {
		driver.get(page(FORM_PAGE, "seleniumdev/formPage.html"));
		List<WebElement> snacks = driver.findElements(By.name("snack"));   // one group = one name
		assertThat(snacks).hasSizeGreaterThanOrEqualTo(4);
		assertThat(selectedValue(snacks)).isEqualTo("cheese and peas");

		driver.findElement(By.id("peas")).click();   // choosing one clears the others in the group
		assertThat(selectedValue(snacks)).isEqualTo("peas");
		assertThat(driver.findElement(By.id("cheese_and_peas")).isSelected()).isFalse();
		assertThat(driver.findElement(By.id("nothing")).isEnabled()).isFalse();
	}

	private static String selectedValue(List<WebElement> group) {
		return group.stream().filter(WebElement::isSelected).map(radio -> radio.getDomAttribute("value"))
				.findFirst().orElse("none");
	}

	@Test
	public void textAreas() {
		driver.get(page(FORM_PAGE, "seleniumdev/formPage.html"));
		WebElement withText = driver.findElement(By.id("withText"));
		assertThat(withText.getDomProperty("value")).isEqualTo("Example text");

		withText.clear();
		withText.sendKeys("Line one\nLine two");   // a text area keeps line breaks
		assertThat(withText.getDomProperty("value")).isEqualTo("Line one\nLine two");

		// Keyboard shortcut: select all (Ctrl+A, or Cmd+A on a Mac), then type over it.
		WebElement empty = driver.findElement(By.id("emptyTextArea"));
		empty.sendKeys("first draft");
		Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
		empty.sendKeys(Keys.chord(selectAll, "a"));   // a chord, then let go of the keys
		empty.sendKeys("final text");
		assertThat(empty.getDomProperty("value")).isEqualTo("final text");

		assertThat(driver.findElement(By.id("notWorkingArea")).isEnabled()).isFalse();
	}
}
