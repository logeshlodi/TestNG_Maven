package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Windows and tabs: every window has a handle. Remember the original handle, switch to the new one,
 * and switch back. Selenium 4 can also open a tab itself with {@code newWindow(WindowType.TAB)}.
 */
public class WindowExamples extends BaseTest {

	@Test
	public void switchToTabOpenedByLink() {
		driver.get(page("windows.html"));
		String original = driver.getWindowHandle();

		driver.findElement(By.id("new-tab")).click();
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.numberOfWindowsToBe(2));

		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(original)) {
				driver.switchTo().window(handle);
			}
		}
		assertThat(driver.getTitle()).isEqualTo("Web table");

		driver.close();                      // closes the tab, not the browser
		driver.switchTo().window(original);  // the driver must be pointed at a window again
		assertThat(driver.getTitle()).isEqualTo("Windows");
	}

	@Test
	public void openNewTabWithSelenium4() {
		driver.get(page("index.html"));
		driver.switchTo().newWindow(WindowType.TAB).get(page("table.html"));
		assertThat(driver.getWindowHandles()).hasSize(2);
		assertThat(driver.getTitle()).isEqualTo("Web table");
	}
}
