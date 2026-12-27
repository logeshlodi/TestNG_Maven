package io.github.logeshlodi.testng.driver;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import io.github.logeshlodi.testng.framework.DriverFactory;

/**
 * A "keyword" wrapper: one method per action, each logging and taking a screenshot. Many in-house
 * frameworks start like this before moving to page objects ({@code framework.pages}).
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The driver was {@code protected static}, shared by every test and thread, which breaks
 *       parallel runs. It now belongs to the wrapper instance and comes from {@link DriverFactory}.</li>
 *   <li>Every method caught exceptions and only printed them, so a failed step let the test go on and
 *       pass. Failures now propagate and fail the test; the screenshot is still taken.</li>
 *   <li>The many enterByX/clickByX pairs share one private method each, instead of copies (DRY).</li>
 *   <li>Screenshots go to {@code target/screenshots}, not a committed folder.</li>
 * </ul>
 */
public class GenericWrapper implements Wrapper {

	protected WebDriver driver;
	private int screenshotNumber = 1;

	@Override
	public void launchBrowser(String url) throws IOException {
		driver = DriverFactory.start();
		driver.get(url);
		System.out.println("Entered url is " + url);
		takeScreenshot();
	}

	public void quitBrowser() {
		DriverFactory.quit();
	}

	@Override
	public void takeScreenshot() throws IOException {
		Path folder = Files.createDirectories(Path.of("target", "screenshots", "wrapper"));
		Files.write(folder.resolve("img" + screenshotNumber++ + ".png"), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
	}

	@Override
	public void enterById(String id, String value) throws IOException {
		enter(By.id(id), value);
	}

	@Override
	public void enterByName(String name, String value) throws IOException {
		enter(By.name(name), value);
	}

	@Override
	public void enterByClass(String classValue, String value) throws IOException {
		enter(By.className(classValue), value);
	}

	@Override
	public void enterByTag(String tagName, String value) throws IOException {
		enter(By.tagName(tagName), value);
	}

	@Override
	public void enterByXpath(String xpath, String value) throws IOException {
		enter(By.xpath(xpath), value);
	}

	@Override
	public void clickByLinkText(String linkText) throws IOException {
		click(By.linkText(linkText));
		System.out.println("Current url is " + driver.getCurrentUrl());
	}

	@Override
	public void clickById(String id) throws IOException {
		click(By.id(id));
	}

	@Override
	public void clickByXpath(String xpath) throws IOException {
		click(By.xpath(xpath));
	}

	@Override
	public void clickByName(String name) throws IOException {
		click(By.name(name));
	}

	@Override
	public void clickByClass(String className) throws IOException {
		click(By.className(className));
	}

	@Override
	public void clickByTag(String tagName) throws IOException {
		click(By.tagName(tagName));
	}

	private void enter(By locator, String value) throws IOException {
		try {
			WebElement element = driver.findElement(locator);
			element.clear();
			element.sendKeys(value);
			System.out.println(locator + " was given the value " + value);
		} finally {
			takeScreenshot();
		}
	}

	private void click(By locator) throws IOException {
		try {
			driver.findElement(locator).click();
			System.out.println(locator + " is clicked");
		} finally {
			takeScreenshot();
		}
	}
}
