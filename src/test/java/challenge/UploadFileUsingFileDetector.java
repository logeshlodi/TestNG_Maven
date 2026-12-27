package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Uploading several files at once: join the absolute paths with a newline in one {@code sendKeys}.
 *
 * <p>On a Grid the paths must exist on the node; {@code DriverFactory} sets a
 * {@code LocalFileDetector} on remote drivers so Selenium copies the files over first.
 *
 * <p>Dec 2026: files.fm changed its page. The test uses {@code www.selenium.dev/selenium/web/upload.html},
 * the page the Selenium project tests uploads with, whose input takes several files. It reads the
 * names of the chosen files from the input's {@code files} list and does not press "Go!", so
 * nothing is sent to the site. It used to open a page that only existed in the local practice site.
 */
public class UploadFileUsingFileDetector extends BaseTest {

	@Test
	public void upload() {
		driver.get(page("https://www.selenium.dev/selenium/web/upload.html", "seleniumdev/upload.html"));
		WebElement input = driver.findElement(By.id("upload"));

		String first = new File("files/sample-upload-1.png").getAbsolutePath();
		String second = new File("files/sample-upload-2.png").getAbsolutePath();
		input.sendKeys(first + "\n" + second);

		@SuppressWarnings("unchecked")
		List<String> chosen = (List<String>) ((JavascriptExecutor) driver)
				.executeScript("return Array.from(arguments[0].files).map(f => f.name);", input);
		assertThat(chosen).containsExactly("sample-upload-1.png", "sample-upload-2.png");
	}
}
