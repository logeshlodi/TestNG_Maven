package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * A slider ({@code <input type="range">}). Dragging lands on a different value for every window
 * width, so set an exact value with the keyboard: Home and End go to the ends, each arrow key moves
 * one step. A click first gives the slider the focus.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/horizontal_slider
 * (0 to 5 in steps of 0.5; #range shows the value).
 */
public class SliderTest extends BaseTest {

	@Test
	public void moveTheSliderWithTheKeyboard() {
		driver.get(page("https://the-internet.herokuapp.com/horizontal_slider", "theinternet/horizontal_slider.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
		WebElement slider = driver.findElement(By.cssSelector("input[type='range']"));
		By shownValue = By.id("range");

		slider.click();                       // the thumb jumps to the middle
		slider.sendKeys(Keys.HOME);
		wait.until(ExpectedConditions.textToBe(shownValue, "0"));

		slider.sendKeys(Keys.ARROW_RIGHT, Keys.ARROW_RIGHT, Keys.ARROW_RIGHT);
		wait.until(ExpectedConditions.textToBe(shownValue, "1.5"));

		slider.sendKeys(Keys.END);
		wait.until(ExpectedConditions.textToBe(shownValue, "5"));
		slider.sendKeys(Keys.ARROW_LEFT);
		wait.until(ExpectedConditions.textToBe(shownValue, "4.5"));
		assertThat(slider.getDomProperty("value")).isEqualTo("4.5");
	}
}
