package io.github.logeshlodi.testng.framework.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Shared helpers for page objects.
 *
 * <p>Page Object Model in one sentence: each page gets a class that knows its locators and offers
 * actions in the language of the business ("sign in"), so tests read like steps and a locator
 * change is fixed in one place.
 *
 * <p>Explicit waits only. Mixing implicit and explicit waits makes timeouts unpredictable, which the
 * Selenium docs warn against.
 */
public abstract class BasePage {

	protected final WebDriver driver;
	protected final WebDriverWait wait;

	protected BasePage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
	}

	protected WebElement visible(By locator) {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
	}

	protected void click(By locator) {
		wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
	}

	protected void type(By locator, String text) {
		WebElement element = visible(locator);
		element.clear();
		element.sendKeys(text);
	}
}
