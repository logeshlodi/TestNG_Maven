package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.openqa.selenium.By;
import org.openqa.selenium.InvalidArgumentException;
import org.openqa.selenium.InvalidSelectorException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Shadow DOM: elements inside a web component's shadow root are hidden from normal locators.
 * Selenium 4 gives {@code getShadowRoot()}; find inside it with CSS selectors (XPath is not
 * supported inside a shadow root).
 *
 * <p>Dec 2026: runs on {@code www.selenium.dev/selenium/web/shadowRootPage.html}, the page the
 * Selenium project uses to test this feature (a custom element whose open shadow root holds a
 * check box), instead of a page that only existed in the local practice site.
 */
public class ShadowDomTest extends BaseTest {

	private static final String SHADOW_PAGE = "https://www.selenium.dev/selenium/web/shadowRootPage.html";

	@Test
	public void clickInsideShadowRoot() {
		driver.get(page(SHADOW_PAGE, "seleniumdev/shadowRootPage.html"));

		assertThat(driver.findElements(By.cssSelector("custom-checkbox-element input")))
				.as("hidden from the normal DOM").isEmpty();

		SearchContext shadowRoot = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();
		WebElement checkbox = shadowRoot.findElement(By.cssSelector("input[type='checkbox']"));
		assertThat(checkbox.isSelected()).isFalse();

		checkbox.click();
		assertThat(checkbox.isSelected()).isTrue();
	}

	@Test
	public void xpathDoesNotWorkInsideShadowRoot() {
		driver.get(page(SHADOW_PAGE, "seleniumdev/shadowRootPage.html"));
		SearchContext shadowRoot = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();

		// Chrome answers "invalid argument", Firefox "invalid selector": use CSS selectors here.
		assertThatThrownBy(() -> shadowRoot.findElement(By.xpath(".//input")))
				.isInstanceOfAny(InvalidArgumentException.class, InvalidSelectorException.class);
	}
}
