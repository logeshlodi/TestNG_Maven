package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.SearchContext;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Shadow DOM: elements inside a web component's shadow root are hidden from normal locators.
 * Selenium 4 gives {@code getShadowRoot()}; find inside it with CSS selectors (XPath is not
 * supported inside a shadow root).
 */
public class ShadowDomExamples extends BaseTest {

	@Test
	public void clickInsideShadowRoot() {
		driver.get(page("shadow.html"));

		assertThat(driver.findElements(By.id("follow"))).as("hidden from the normal DOM").isEmpty();

		SearchContext shadow = driver.findElement(By.id("card")).getShadowRoot();
		assertThat(shadow.findElement(By.cssSelector("#name")).getText()).isEqualTo("Ada Lovelace");

		shadow.findElement(By.cssSelector("#follow")).click();
		assertThat(shadow.findElement(By.cssSelector("#state")).getText()).isEqualTo("Following");
	}
}
