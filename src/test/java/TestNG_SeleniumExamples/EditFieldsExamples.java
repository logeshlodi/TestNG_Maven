package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/** Typing, appending with TAB, reading a default value, clearing, and checking a disabled field. */
public class EditFieldsExamples extends BaseTest {

	@Test
	public void editFields() {
		driver.get(page("edit.html"));

		WebElement email = driver.findElement(By.id("email"));
		email.sendKeys("learner@example.com");
		assertThat(email.getDomProperty("value")).isEqualTo("learner@example.com");

		WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
		appendText.sendKeys("Text" + Keys.TAB);
		assertThat(appendText.getDomProperty("value")).isEqualTo("Append Text");

		// getAttribute() is deprecated in Selenium 4: use getDomAttribute() for the HTML attribute
		// or getDomProperty() for the live value.
		String text = driver.findElement(By.name("username")).getDomProperty("value");
		System.out.println("Get the Text in Textbox : " + text);
		assertThat(text).isEqualTo("TestLeaf");

		WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
		clearText.clear();
		assertThat(clearText.getDomProperty("value")).isEmpty();

		WebElement disabled = driver.findElement(By.xpath("//input[@disabled]"));
		System.out.println("Text box enabled : " + disabled.isEnabled());
		assertThat(disabled.isEnabled()).isFalse();
	}
}
