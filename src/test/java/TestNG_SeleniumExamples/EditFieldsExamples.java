package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Typing, appending with TAB, reading a default value, clearing, and checking a disabled field.
 *
 * <p>Dec 2026: LeafGround replaced its old {@code Edit.html} with {@code input.xhtml}, which has the
 * same tasks. Its ids are made up by the page framework and can change, so each field is found from
 * the {@code <h5>} heading above it.
 */
public class EditFieldsExamples extends BaseTest {

	static final String INPUT_PAGE = "https://www.leafground.com/input.xhtml";

	/** The first field after the {@code <h5>} heading that starts with the given words. */
	static By fieldAfter(String heading) {
		return By.xpath("//h5[starts-with(normalize-space(),'" + heading + "')]/following::input[1]");
	}

	@Test
	public void editFields() {
		driver.get(page(INPUT_PAGE, "leafground/input.html"));

		WebElement email = driver.findElement(fieldAfter("Type email and Tab"));
		email.sendKeys("learner@example.com" + Keys.TAB);
		assertThat(email.getDomProperty("value")).isEqualTo("learner@example.com");
		assertThat(driver.switchTo().activeElement()).as("TAB moved the focus on").isNotEqualTo(email);

		WebElement appendText = driver.findElement(fieldAfter("Append Country to this City"));
		appendText.sendKeys(" India" + Keys.TAB);
		assertThat(appendText.getDomProperty("value")).isEqualTo("Chennai India");

		// getAttribute() is deprecated in Selenium 4: use getDomAttribute() for the HTML attribute
		// or getDomProperty() for the live value.
		String text = driver.findElement(fieldAfter("Retrieve the typed text")).getDomProperty("value");
		System.out.println("Get the Text in Textbox : " + text);
		assertThat(text).isEqualTo("My learning is superb so far.");

		WebElement clearText = driver.findElement(fieldAfter("Clear the typed text"));
		clearText.clear();
		assertThat(clearText.getDomProperty("value")).isEmpty();

		WebElement disabled = driver.findElement(fieldAfter("Verify if text box is disabled"));
		System.out.println("Text box enabled : " + disabled.isEnabled());
		assertThat(disabled.isEnabled()).isFalse();
	}
}
