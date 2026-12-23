package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Waits. The page shows "Hello World!" 1.5 seconds after you press Start.
 *
 * <ul>
 *   <li><b>Implicit wait</b> ({@code driver.manage().timeouts().implicitlyWait}) applies to every
 *       findElement. Simple, but it can't wait for "visible" or "clickable", and mixed with explicit
 *       waits it makes timeouts unpredictable. The older examples in this repo used it.</li>
 *   <li><b>Explicit wait</b> ({@link WebDriverWait}) waits for one condition on one element.</li>
 *   <li><b>Fluent wait</b> ({@link FluentWait}) is an explicit wait where you choose the polling
 *       interval and which exceptions to ignore.</li>
 *   <li>{@code Thread.sleep} always waits the full time, slowing every run. Avoid it.</li>
 * </ul>
 */
public class WaitExamples extends BaseTest {

	@Test
	public void explicitWait() {
		driver.get(page("dynamic.html"));
		driver.findElement(By.id("start")).click();

		WebElement finish = new WebDriverWait(driver, Duration.ofSeconds(5))
				.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));

		assertThat(finish.getText()).isEqualTo("Hello World!");
	}

	@Test
	public void fluentWait() {
		driver.get(page("dynamic.html"));
		driver.findElement(By.id("start")).click();

		String text = new FluentWait<>(driver)
				.withTimeout(Duration.ofSeconds(5))
				.pollingEvery(Duration.ofMillis(200))
				.ignoring(NoSuchElementException.class)
				.until(d -> {
					WebElement el = d.findElement(By.id("finish"));
					return el.isDisplayed() ? el.getText() : null;
				});

		assertThat(text).isEqualTo("Hello World!");
	}
}
