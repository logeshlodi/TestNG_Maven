package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Frames inside frames, and a form inside an iframe. Switch one level at a time:
 * {@code frame(...)} goes down, {@code parentFrame()} goes up one level and {@code defaultContent()}
 * goes back to the top page. {@code frameToBeAvailableAndSwitchToIt} waits for a frame that loads
 * late and switches into it. For a first look at frames see {@link FrameTest}.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/nested_frames (LEFT,
 * MIDDLE, RIGHT inside the top frame, BOTTOM below) and www.selenium.dev/selenium/web/iframes.html
 * (Selenium's own test page: a form page inside an iframe).
 */
public class FramesAndIframesTest extends BaseTest {

	@Test
	public void nestedFrames() {
		driver.get(page("https://the-internet.herokuapp.com/nested_frames", "theinternet/nested_frames.html"));

		driver.switchTo().frame("frame-top").switchTo().frame("frame-middle");   // by name, two levels down
		assertThat(driver.findElement(By.id("content")).getText()).isEqualTo("MIDDLE");

		driver.switchTo().parentFrame().switchTo().frame("frame-left");           // up one, then into a sibling
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("LEFT");

		driver.switchTo().defaultContent().switchTo().frame("frame-bottom");      // back to the top, then down
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("BOTTOM");

		driver.switchTo().defaultContent().switchTo().frame(0).switchTo().frame(2); // by index: top, then right
		assertThat(driver.findElement(By.tagName("body")).getText()).isEqualTo("RIGHT");
	}

	@Test
	public void fillAFormInsideAnIframe() {
		driver.get(page("https://www.selenium.dev/selenium/web/iframes.html", "seleniumdev/iframes.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		assertThat(driver.findElement(By.id("iframe_page_heading")).getText()).isEqualTo("This is the heading");

		wait.until(ExpectedConditions.frameToBeAvailableAndSwitchToIt("iframe1"));
		driver.findElement(By.id("email")).sendKeys("learner@example.com");
		driver.findElement(By.id("age")).sendKeys("30");
		driver.findElement(By.id("submitButton")).click();

		// The form opens its result page inside the iframe. getTitle() is always the top page's
		// title, so ask the frame's own document.
		wait.until(browser -> "We Arrive Here".equals(((JavascriptExecutor) browser).executeScript("return document.title")));

		driver.switchTo().defaultContent();
		assertThat(driver.getTitle()).isEqualTo("This page has iframes");
	}
}
