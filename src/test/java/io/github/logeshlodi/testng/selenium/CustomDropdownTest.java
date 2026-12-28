package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * A custom drop-down: a list drawn by JavaScript over a hidden {@code <select>} (jQuery UI's
 * selectmenu; React-Select and Material UI work the same way). {@code Select} only drives a real,
 * visible {@code <select>}, so click the button that opens the list, wait for the option, click it,
 * and read the button's text.
 *
 * <p>Dec 2026: new example (coverage round), on jQuery UI's own selectmenu demo,
 * {@code jqueryui.com/resources/demos/selectmenu/default.html}.
 */
public class CustomDropdownTest extends BaseTest {

	private static final String SELECTMENU = "https://jqueryui.com/resources/demos/selectmenu/default.html";

	@Test
	public void pickAnOptionFromACustomDropdown() {
		driver.get(page(SELECTMENU, "jqueryui/selectmenu-default.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement speedButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("speed-button")));
		assertThat(speedButton.getText()).isEqualTo("Medium");
		speedButton.click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//ul[@id='speed-menu']//div[normalize-space()='Fast']"))).click();

		assertThat(driver.findElement(By.cssSelector("#speed-button .ui-selectmenu-text")).getText()).isEqualTo("Fast");
		// The hidden <select> follows the widget. getText() of a hidden element is "", so read its value.
		assertThat(driver.findElement(By.id("speed")).getDomProperty("value")).isEqualTo("Fast");
	}

	@Test
	public void placeholderOptionCanNotBeChosen() {
		driver.get(page(SELECTMENU, "jqueryui/selectmenu-default.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

		WebElement titleButton = wait.until(ExpectedConditions.elementToBeClickable(By.id("salutation-button")));
		assertThat(titleButton.getText()).isEqualTo("Please pick one");
		titleButton.click();
		WebElement placeholder = wait.until(ExpectedConditions.visibilityOfElementLocated(
				By.xpath("//ul[@id='salutation-menu']/li[1]")));
		assertThat(placeholder.getDomAttribute("class")).contains("ui-state-disabled");
		driver.findElement(By.xpath("//ul[@id='salutation-menu']//div[normalize-space()='Dr.']")).click();
		assertThat(titleButton.getText()).isEqualTo("Dr.");
	}
}
