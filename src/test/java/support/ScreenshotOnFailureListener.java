package support;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestListener;
import org.testng.ITestResult;

import framework.DriverFactory;

/**
 * Saves a screenshot to {@code target/screenshots} when a browser test fails.
 *
 * <p>A TestNG {@link ITestListener} reacts to test events without touching test code (Observer
 * pattern). TestNG calls {@code onTestFailure} before {@code @AfterMethod}, so the browser is still
 * open. CI uploads the folder, so you can see what the page looked like. It also prints the page's
 * address and title, which is often enough to see that a live site changed or showed an error page.
 */
public class ScreenshotOnFailureListener implements ITestListener {

	@Override
	public void onTestFailure(ITestResult result) {
		WebDriver driver;
		try {
			driver = DriverFactory.get();
		} catch (IllegalStateException noBrowser) {
			return;
		}
		try {
			System.out.println("Failed on " + driver.getCurrentUrl() + " (title: \"" + driver.getTitle() + "\")");
			String text = driver.findElement(org.openqa.selenium.By.tagName("body")).getText().replaceAll("\\s+", " ").trim();
			System.out.println("Page text: " + (text.length() > 300 ? text.substring(0, 300) + "..." : text));
		} catch (RuntimeException e) {
			// An open alert or a closed window: the screenshot below says what it can.
		}
		try {
			Path folder = Files.createDirectories(Path.of("target", "screenshots"));
			Path file = folder.resolve(result.getTestClass().getRealClass().getSimpleName() + "-"
					+ result.getMethod().getMethodName() + "-" + System.currentTimeMillis() + ".png");
			Files.write(file, ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
			System.out.println("Screenshot saved: " + file);
		} catch (IOException | RuntimeException e) {
			System.out.println("Could not save a screenshot: " + e.getMessage());
		}
	}
}
