package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Reading a button's position, colour and size, whether it is enabled, and clicking a button that
 * navigates.
 *
 * <p>Dec 2026: LeafGround replaced its old {@code Button.html} with {@code button.xhtml}, which has
 * the same tasks. Its ids are made up by the page framework ({@code j_idt88:j_idt90}) and can
 * change, so each button is found from the {@code <h5>} heading above it. The old checks against
 * fixed values (light green, 120 pixels wide) belonged to the old page; the test now checks that
 * the values make sense, and Selenium 4's {@code getRect()} against them.
 */
public class ButtonTest extends BaseTest {

	/** The first button after the {@code <h5>} heading that starts with the given words. */
	private static By buttonAfter(String heading) {
		return By.xpath("//h5[starts-with(normalize-space(),'" + heading + "')]/following::button[1]");
	}

	@Test
	public void button() {
		driver.get(page("https://www.leafground.com/button.xhtml", "leafground/button.html"));

		// Get Position
		Point position = driver.findElement(buttonAfter("Find the position of the Submit button")).getLocation();
		System.out.printf("X Value is : %d  Y Value is : %d%n", position.getX(), position.getY());
		assertThat(position.getX()).isPositive();

		// Get Color: Chrome reports "rgba(96, 125, 139, 1)", Firefox "rgb(96, 125, 139)".
		String color = driver.findElement(buttonAfter("Find the Save button color")).getCssValue("background-color");
		System.out.println("Color of the Button : " + color);
		assertThat(color).matches("rgba?\\(.*\\)");

		// Get Size, and getRect(), which gives position and size together
		WebElement sizedButton = driver.findElement(buttonAfter("Find the height and width of this button"));
		Dimension size = sizedButton.getSize();
		System.out.printf("Height is : %d  Width is : %d%n", size.getHeight(), size.getWidth());
		assertThat(size.getWidth()).isPositive();
		assertThat(sizedButton.getRect().getDimension()).isEqualTo(size);

		// Enabled or not
		assertThat(driver.findElement(buttonAfter("Confirm if the button is disabled")).isEnabled()).isFalse();

		// Click Button: it opens LeafGround's dashboard, so the title changes
		String titleBefore = driver.getTitle();
		driver.findElement(buttonAfter("Click and Confirm title")).click();
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(browser -> !titleBefore.equals(browser.getTitle()));
		System.out.println("Title after the click : " + driver.getTitle());
		assertThat(driver.getTitle()).isNotEqualTo(titleBefore);
	}
}
