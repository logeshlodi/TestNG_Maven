package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * JavaScriptExecutor: run JavaScript in the page. Useful for reading values, scrolling and
 * highlighting. Clicking or typing through JavaScript skips the checks a real user would hit
 * (hidden or covered elements), so use it as a last resort for actions.
 *
 * <p>Dec 2026: runs on LeafGround's {@code input.xhtml} (see {@link EditFieldsTest}); the title
 * read through JavaScript is compared with {@code getTitle()} instead of a fixed text.
 */
public class JavaScriptExecutorTest extends BaseTest {

	@Test
	public void runJavaScript() {
		driver.get(page(EditFieldsTest.INPUT_PAGE, "leafground/input.html"));
		JavascriptExecutor jsExecutor = (JavascriptExecutor) driver;

		String title = (String) jsExecutor.executeScript("return document.title;");
		assertThat(title).isNotBlank().isEqualTo(driver.getTitle());

		WebElement nameField = driver.findElement(EditFieldsTest.fieldAfter("Type your name"));
		jsExecutor.executeScript("arguments[0].scrollIntoView(true); arguments[0].style.border='3px solid red';", nameField);
		jsExecutor.executeScript("arguments[0].value = arguments[1];", nameField, "Set by JavaScript");

		assertThat(nameField.getDomProperty("value")).isEqualTo("Set by JavaScript");
	}
}
