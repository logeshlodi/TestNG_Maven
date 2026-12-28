package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Platform;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * The keyboard: single keys with {@code sendKeys(Keys.X)}, a key held down with
 * {@code Actions.keyDown/keyUp}, and a shortcut with {@code Keys.chord}.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/key_presses, which
 * writes the last key pressed into #result ("You entered: SPACE").
 */
public class KeyboardTest extends BaseTest {

	private static final String KEY_PRESSES = "https://the-internet.herokuapp.com/key_presses";

	@Test
	public void singleKeys() {
		driver.get(page(KEY_PRESSES, "theinternet/key_presses.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
		WebElement input = driver.findElement(By.id("target"));
		By result = By.id("result");

		input.sendKeys("a");
		wait.until(ExpectedConditions.textToBe(result, "You entered: A"));
		input.sendKeys(Keys.SPACE);
		wait.until(ExpectedConditions.textToBe(result, "You entered: SPACE"));
		input.sendKeys(Keys.ARROW_LEFT);
		wait.until(ExpectedConditions.textToBe(result, "You entered: LEFT"));
		input.sendKeys(Keys.ESCAPE);
		wait.until(ExpectedConditions.textToBe(result, "You entered: ESCAPE"));
	}

	@Test
	public void holdShiftAndUseAShortcut() {
		driver.get(page(KEY_PRESSES, "theinternet/key_presses.html"));
		WebElement input = driver.findElement(By.id("target"));

		// Shift held down while "b" is typed gives a capital B, as on a real keyboard.
		new Actions(driver).click(input).keyDown(Keys.SHIFT).sendKeys("b").keyUp(Keys.SHIFT).sendKeys("c").perform();
		assertThat(input.getDomProperty("value")).isEqualTo("Bc");

		// Select all, then Backspace: the field is empty. Macs use Cmd instead of Ctrl.
		Keys selectAll = Platform.getCurrent().is(Platform.MAC) ? Keys.COMMAND : Keys.CONTROL;
		input.sendKeys(Keys.chord(selectAll, "a"));
		input.sendKeys(Keys.BACK_SPACE);
		assertThat(input.getDomProperty("value")).isEmpty();
	}
}
