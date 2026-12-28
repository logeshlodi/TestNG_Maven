package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.firefox.HasFullPageScreenshot;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Screenshots on purpose (the listener in {@code support} takes one when a test fails): of the
 * window, of one element, as Base64 for a report, and of the whole page in Firefox. Each is a PNG,
 * saved in {@code target/screenshots}.
 *
 * <p>Dec 2026: new example (coverage round), on the home page of the-internet.herokuapp.com.
 */
public class ScreenshotTest extends BaseTest {

	private static final byte[] PNG_SIGNATURE = { (byte) 0x89, 'P', 'N', 'G' };

	@Test
	public void windowElementAndBase64Screenshots() throws IOException {
		driver.get(page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
		Path folder = Files.createDirectories(Path.of("target", "screenshots"));

		File window = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
		Path windowShot = Files.copy(window.toPath(), folder.resolve("ScreenshotTest-window.png"), StandardCopyOption.REPLACE_EXISTING);
		assertThat(Files.readAllBytes(windowShot)).startsWith(PNG_SIGNATURE);

		WebElement heading = driver.findElement(By.tagName("h1"));
		Path headingShot = Files.write(folder.resolve("ScreenshotTest-heading.png"), heading.getScreenshotAs(OutputType.BYTES));
		assertThat(Files.readAllBytes(headingShot)).startsWith(PNG_SIGNATURE);
		assertThat(Files.size(headingShot)).isLessThan(Files.size(windowShot));   // only the element

		String base64 = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BASE64);   // for HTML reports
		assertThat(Base64.getDecoder().decode(base64)).startsWith(PNG_SIGNATURE);

		if (driver instanceof HasFullPageScreenshot firefox) {   // the whole page, beyond the window
			Path fullPage = Files.write(folder.resolve("ScreenshotTest-full-page.png"), firefox.getFullPageScreenshotAs(OutputType.BYTES));
			assertThat(Files.readAllBytes(fullPage)).startsWith(PNG_SIGNATURE);
		}
	}
}
