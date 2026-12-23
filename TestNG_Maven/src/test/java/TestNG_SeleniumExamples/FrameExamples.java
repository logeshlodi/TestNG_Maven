package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchElementException;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * iframes: an element inside a frame can't be found until you switch into the frame. Switch by
 * index, name/id or WebElement; {@code defaultContent()} goes back to the top page and
 * {@code parentFrame()} goes up one level.
 */
public class FrameExamples extends BaseTest {

	@Test
	public void switchIntoFrameAndBack() {
		driver.get(page("frames.html"));

		assertThat(driver.findElements(By.id("draggable"))).as("not visible from the top page").isEmpty();

		WebElement frame = driver.findElement(By.className("demo-frame"));
		driver.switchTo().frame(frame);
		assertThat(driver.findElement(By.id("draggable")).getText()).isEqualTo("Drag me around");

		driver.switchTo().defaultContent();
		assertThat(driver.findElement(By.linkText("Download")).isDisplayed()).isTrue();
	}

	@Test(expectedExceptions = NoSuchElementException.class)
	public void findingWithoutSwitchingFails() {
		driver.get(page("frames.html"));
		driver.findElement(By.id("draggable"));
	}
}
