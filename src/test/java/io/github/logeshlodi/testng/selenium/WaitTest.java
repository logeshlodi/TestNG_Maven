package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.FluentWait;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Waits. The page adds "Hello World!" about 5 seconds after you press Start.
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
 *
 * <p>Dec 2026: runs on the-internet.herokuapp.com/dynamic_loading/2 ("Element rendered after the
 * fact"), the public page the local copy was modelled on; the wait limit went from 5 to 15 seconds
 * because the live page takes 5.
 */
public class WaitTest extends BaseTest {

	private static final String DYNAMIC_LOADING = "https://the-internet.herokuapp.com/dynamic_loading/2";

	@Test
	public void explicitWait() {
		driver.get(page(DYNAMIC_LOADING, "theinternet/dynamic_loading/2.html"));
		driver.findElement(By.cssSelector("#start button")).click();

		WebElement finishMessage = new WebDriverWait(driver, Duration.ofSeconds(15))
				.until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));

		assertThat(finishMessage.getText()).isEqualTo("Hello World!");
	}

	@Test
	public void fluentWait() {
		driver.get(page(DYNAMIC_LOADING, "theinternet/dynamic_loading/2.html"));
		driver.findElement(By.cssSelector("#start button")).click();

		String finishText = new FluentWait<>(driver)
				.withTimeout(Duration.ofSeconds(15))
				.pollingEvery(Duration.ofMillis(200))
				.ignoring(NoSuchElementException.class)
				.until(browser -> {
					WebElement finishElement = browser.findElement(By.id("finish"));
					return finishElement.isDisplayed() ? finishElement.getText() : null;
				});

		assertThat(finishText).isEqualTo("Hello World!");
	}
}
