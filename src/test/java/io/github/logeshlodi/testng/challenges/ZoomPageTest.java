package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Zooming a page with JavaScript and taking screenshots before and after.
 *
 * <p>Modernized: screenshots go to {@code target/screenshots} (not committed), and the test checks
 * both images were written.
 *
 * <p>Dec 2026: back on jqueryui.com/draggable/, the page it was written for; it used to open a
 * local copy only.
 */
public class ZoomPageTest extends BaseTest {

	private int screenshotNumber = 1;

	@Test
	public void zoomWithJavaScript() throws IOException {
		driver.get(page("https://jqueryui.com/draggable/", "jqueryui/draggable.html"));
		Path beforeZoom = takeScreenshot();

		driver.switchTo().frame(0);
		((JavascriptExecutor) driver).executeScript("document.body.style.zoom='170%'");
		driver.switchTo().defaultContent();
		Path afterZoom = takeScreenshot();

		assertThat(beforeZoom).exists();
		assertThat(afterZoom).exists();
	}

	private Path takeScreenshot() throws IOException {
		byte[] screenshotBytes = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		Path screenshotFile = Files.createDirectories(Path.of("target", "screenshots")).resolve("ZoomPage" + screenshotNumber++ + ".png");
		Files.write(screenshotFile, screenshotBytes);
		return screenshotFile;
	}
}
