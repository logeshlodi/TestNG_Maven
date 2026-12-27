package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Zooming a page with JavaScript and taking screenshots before and after.
 *
 * <p>Modernized: screenshots go to {@code target/screenshots} (not committed), and the test checks
 * both images were written.
 *
 * <p>Dec 2026: back on jqueryui.com/draggable/, the page it was written for; it used to open a
 * local copy only.
 */
public class ZoomPage extends BaseTest {

	private int shot = 1;

	@Test
	public void zoom() throws IOException {
		driver.get(page("https://jqueryui.com/draggable/", "jqueryui/draggable.html"));
		Path before = takeSnap();

		driver.switchTo().frame(0);
		((JavascriptExecutor) driver).executeScript("document.body.style.zoom='170%'");
		driver.switchTo().defaultContent();
		Path after = takeSnap();

		assertThat(before).exists();
		assertThat(after).exists();
	}

	private Path takeSnap() throws IOException {
		byte[] png = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		Path file = Files.createDirectories(Path.of("target", "screenshots")).resolve("ZoomPage" + shot++ + ".png");
		Files.write(file, png);
		return file;
	}
}
