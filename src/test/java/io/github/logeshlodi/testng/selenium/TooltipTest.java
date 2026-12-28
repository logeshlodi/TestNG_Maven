package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Tooltips. A browser's own tooltip is the {@code title} attribute: read it, there is nothing to
 * hover. A tooltip drawn by the page appears as an element while the mouse is over the field:
 * hover with {@link Actions}, then wait for it.
 *
 * <p>Dec 2026: new example (coverage round), on jQuery UI's tooltip demo,
 * {@code jqueryui.com/resources/demos/tooltip/default.html}.
 */
public class TooltipTest extends BaseTest {

	private static final String TEXT = "We ask for your age only for statistical purposes.";

	@Test
	public void hoverShowsTheTooltip() {
		driver.get(page("https://jqueryui.com/resources/demos/tooltip/default.html", "jqueryui/tooltip-default.html"));
		WebElement age = driver.findElement(By.id("age"));
		assertThat(age.getDomAttribute("title")).isEqualTo(TEXT);

		new Actions(driver).moveToElement(age).perform();
		WebElement tooltip = new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(
						By.xpath("//div[contains(@class,'ui-tooltip-content')][normalize-space()=\"" + TEXT + "\"]")));
		assertThat(tooltip.getText()).isEqualTo(TEXT);
	}
}
