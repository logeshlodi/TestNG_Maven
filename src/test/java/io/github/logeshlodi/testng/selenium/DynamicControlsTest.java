package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Waiting for elements that disappear, come back, or become enabled: {@code invisibilityOfElementLocated},
 * {@code visibilityOfElementLocated}, {@code elementToBeClickable} and {@code textToBe}. For
 * content that appears after a delay see {@link WaitTest}.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/dynamic_controls
 * (each button changes the page after about three seconds).
 */
public class DynamicControlsTest extends BaseTest {

	private static final String DYNAMIC_CONTROLS = "https://the-internet.herokuapp.com/dynamic_controls";

	@Test
	public void elementDisappearsAndComesBack() {
		driver.get(page(DYNAMIC_CONTROLS, "theinternet/dynamic_controls.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		By checkbox = By.id("checkbox");
		By button = By.cssSelector("#checkbox-example button");

		driver.findElement(button).click();   // Remove
		wait.until(ExpectedConditions.invisibilityOfElementLocated(checkbox));
		wait.until(ExpectedConditions.textToBe(By.id("message"), "It's gone!"));
		assertThat(driver.findElements(checkbox)).isEmpty();

		wait.until(ExpectedConditions.textToBe(button, "Add"));
		driver.findElement(button).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(checkbox));
		wait.until(ExpectedConditions.textToBe(By.id("message"), "It's back!"));
	}

	@Test
	public void fieldBecomesEnabled() {
		driver.get(page(DYNAMIC_CONTROLS, "theinternet/dynamic_controls.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		WebElement field = driver.findElement(By.cssSelector("#input-example input"));
		assertThat(field.isEnabled()).isFalse();

		driver.findElement(By.cssSelector("#input-example button")).click();   // Enable
		wait.until(ExpectedConditions.elementToBeClickable(field)).sendKeys("now I can type");
		assertThat(driver.findElement(By.id("message")).getText()).isEqualTo("It's enabled!");
		assertThat(field.getDomProperty("value")).isEqualTo("now I can type");
	}
}
