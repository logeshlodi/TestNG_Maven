package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * JavaScriptExecutor: run JavaScript in the page. Useful for reading values, scrolling and
 * highlighting. Clicking or typing through JavaScript skips the checks a real user would hit
 * (hidden or covered elements), so use it as a last resort for actions.
 *
 * <p>Dec 2026: runs on LeafGround's {@code input.xhtml} (see {@link EditFieldsExamples}); the title
 * read through JavaScript is compared with {@code getTitle()} instead of a fixed text.
 */
public class JavaScriptExecutorExamples extends BaseTest {

	@Test
	public void runJavaScript() {
		driver.get(page(EditFieldsExamples.INPUT_PAGE, "leafground/input.html"));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		String title = (String) js.executeScript("return document.title;");
		assertThat(title).isNotBlank().isEqualTo(driver.getTitle());

		WebElement name = driver.findElement(EditFieldsExamples.fieldAfter("Type your name"));
		js.executeScript("arguments[0].scrollIntoView(true); arguments[0].style.border='3px solid red';", name);
		js.executeScript("arguments[0].value = arguments[1];", name, "Set by JavaScript");

		assertThat(name.getDomProperty("value")).isEqualTo("Set by JavaScript");
	}
}
