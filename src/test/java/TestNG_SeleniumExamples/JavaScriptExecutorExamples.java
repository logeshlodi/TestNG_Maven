package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * JavaScriptExecutor: run JavaScript in the page. Useful for reading values, scrolling and
 * highlighting. Clicking or typing through JavaScript skips the checks a real user would hit
 * (hidden or covered elements), so use it as a last resort for actions.
 */
public class JavaScriptExecutorExamples extends BaseTest {

	@Test
	public void runJavaScript() {
		driver.get(page("edit.html"));
		JavascriptExecutor js = (JavascriptExecutor) driver;

		String title = (String) js.executeScript("return document.title;");
		assertThat(title).isEqualTo("Edit fields");

		WebElement email = driver.findElement(By.id("email"));
		js.executeScript("arguments[0].scrollIntoView(true); arguments[0].style.border='3px solid red';", email);
		js.executeScript("arguments[0].value = arguments[1];", email, "set-by-js@example.com");

		assertThat(email.getDomProperty("value")).isEqualTo("set-by-js@example.com");
	}
}
