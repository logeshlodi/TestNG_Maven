package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Uploading several files at once: join the absolute paths with a newline in one {@code sendKeys}.
 *
 * <p>On a Grid the paths must exist on the node; {@code DriverFactory} sets a
 * {@code LocalFileDetector} on remote drivers so Selenium copies the files over first.
 *
 * <p>Modernized: files.fm changed its page; the practice upload page lists what it received, so the
 * test can check both files arrived.
 */
public class UploadFileUsingFileDetector extends BaseTest {

	@Test
	public void upload() {
		driver.get(page("upload.html"));
		WebElement input = driver.findElement(By.id("file-upload"));

		String first = new File("files/sample-upload-1.png").getAbsolutePath();
		String second = new File("files/sample-upload-2.png").getAbsolutePath();
		input.sendKeys(first + "\n" + second);

		assertThat(driver.findElements(By.cssSelector("#uploaded-files li")))
				.extracting(WebElement::getText)
				.containsExactly("sample-upload-1.png", "sample-upload-2.png");
	}
}
