package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * JavaScript alerts: accept, dismiss, type into a prompt, read a multi-line alert, and close a
 * modal window that is NOT a browser alert (it is part of the page, so find it like any other
 * element; {@code switchTo().alert()} would throw {@code NoAlertPresentException}).
 *
 * <p>Modernized: waits for the alert instead of assuming it is there, and asserts the outcome
 * instead of only printing.
 *
 * <p>Dec 2026: the LeafGround alert page this was written for is gone. The browser alerts now come
 * from the-internet.herokuapp.com/javascript_alerts and the modal window ("sweet alert") from
 * /entry_ad, the practice site Sauce Labs keeps. That site has no multi-line alert, so the test
 * opens one with JavaScript, which also shows how.
 */
public class AlertTest extends BaseTest {

	@Test
	public void alert() {
		driver.get(page("https://the-internet.herokuapp.com/javascript_alerts", "theinternet/javascript_alerts.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
		Alert simpleAlert = wait.until(ExpectedConditions.alertIsPresent());
		assertThat(simpleAlert.getText()).isEqualTo("I am a JS Alert");
		simpleAlert.accept();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You successfully clicked an alert");

		driver.findElement(By.xpath("//button[text()='Click for JS Confirm']")).click();
		wait.until(ExpectedConditions.alertIsPresent()).dismiss();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You clicked: Cancel");

		driver.findElement(By.xpath("//button[text()='Click for JS Prompt']")).click();
		Alert promptAlert = wait.until(ExpectedConditions.alertIsPresent());
		promptAlert.sendKeys("Hi");
		promptAlert.accept();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You entered: Hi");

		// setTimeout lets executeScript return before the alert blocks the page.
		((JavascriptExecutor) driver).executeScript("setTimeout(() => alert('Hello\\nHow are you today?'), 0);");
		Alert multiLineAlert = wait.until(ExpectedConditions.alertIsPresent());
		assertThat(multiLineAlert.getText()).contains("\n");
		multiLineAlert.accept();
	}

	@Test
	public void modalWindowIsPartOfThePage() {
		driver.get(page("https://the-internet.herokuapp.com/entry_ad", "theinternet/entry_ad.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement modal = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("modal")));
		assertThat(modal.findElement(By.tagName("h3")).getText()).isEqualToIgnoringCase("This is a modal window");

		// The window grows in with an animation, so a click right away can miss "Close": try again
		// until the window is gone.
		By closeLink = By.xpath("//div[@id='modal']//div[@class='modal-footer']/p[text()='Close']");
		wait.ignoring(ElementClickInterceptedException.class).ignoring(ElementNotInteractableException.class)
				.until(browser -> {
					if (modal.isDisplayed()) {
						browser.findElement(closeLink).click();
					}
					return !modal.isDisplayed();
				});
		assertThat(modal.isDisplayed()).isFalse();
	}
}
