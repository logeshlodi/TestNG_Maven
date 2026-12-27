package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * iframes: an element inside a frame can't be found until you switch into the frame. Switch by
 * index, name/id or WebElement; {@code defaultContent()} goes back to the top page and
 * {@code parentFrame()} goes up one level.
 *
 * <p>Dec 2026: back on jqueryui.com/draggable/, the page this lesson was written for (the demo sits
 * in an iframe with the class {@code demo-frame}); it used to open a local copy only.
 */
public class FrameTest extends BaseTest {

	static final String DRAGGABLE_PAGE = "https://jqueryui.com/draggable/";

	@Test
	public void switchIntoFrameAndBack() {
		driver.get(page(DRAGGABLE_PAGE, "jqueryui/draggable.html"));

		assertThat(driver.findElements(By.id("draggable"))).as("not visible from the top page").isEmpty();

		WebElement demoFrame = driver.findElement(By.className("demo-frame"));
		driver.switchTo().frame(demoFrame);
		assertThat(driver.findElement(By.id("draggable")).getText()).isEqualTo("Drag me around");

		driver.switchTo().defaultContent();
		assertThat(driver.findElement(By.linkText("Download")).isDisplayed()).isTrue();
	}

	@Test(expectedExceptions = NoSuchElementException.class)
	public void findingWithoutSwitchingFails() {
		driver.get(page(DRAGGABLE_PAGE, "jqueryui/draggable.html"));
		driver.findElement(By.id("draggable"));
	}
}
