package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WindowType;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Windows and tabs: every window has a handle. Remember the original handle, switch to the new one,
 * and switch back. Selenium 4 can also open a tab itself with {@code newWindow(WindowType.TAB)}.
 *
 * <p>Dec 2026: runs on the-internet.herokuapp.com/windows, whose "Click Here" link opens a tab
 * titled "New Window", instead of a page that only existed in the local practice site.
 */
public class WindowTest extends BaseTest {

	@Test
	public void switchToTabOpenedByLink() {
		driver.get(page("https://the-internet.herokuapp.com/windows", "theinternet/windows.html"));
		String originalWindow = driver.getWindowHandle();

		driver.findElement(By.linkText("Click Here")).click();
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.numberOfWindowsToBe(2));

		for (String handle : driver.getWindowHandles()) {
			if (!handle.equals(originalWindow)) {
				driver.switchTo().window(handle);
			}
		}
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.titleIs("New Window"));
		assertThat(driver.findElement(By.tagName("h3")).getText()).isEqualTo("New Window");

		driver.close();                      // closes the tab, not the browser
		driver.switchTo().window(originalWindow);  // the driver must be pointed at a window again
		assertThat(driver.getTitle()).isEqualTo("The Internet");
	}

	@Test
	public void openNewTabWithSelenium4() {
		driver.get(page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
		driver.switchTo().newWindow(WindowType.TAB)
				.get(page("https://the-internet.herokuapp.com/tables", "theinternet/tables.html"));
		assertThat(driver.getWindowHandles()).hasSize(2);
		assertThat(driver.findElement(By.tagName("h3")).getText()).startsWith("Data Tables");
	}
}
