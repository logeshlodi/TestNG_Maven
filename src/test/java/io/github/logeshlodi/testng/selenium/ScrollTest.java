package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Scrolling: with the mouse wheel ({@code Actions.scrollByAmount}) and
 * with JavaScript, and an "infinite scroll" page that adds content each time you reach the bottom.
 * Wait for the new content; never count on it being there right after the scroll.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/infinite_scroll (each
 * new block is a {@code div.jscroll-added}).
 */
public class ScrollTest extends BaseTest {

	private static final By BLOCKS = By.cssSelector(".jscroll-added");

	@Test
	public void infiniteScrollLoadsMoreWhenYouReachTheBottom() {
		driver.get(page("https://the-internet.herokuapp.com/infinite_scroll", "theinternet/infinite_scroll.html"));
		JavascriptExecutor javascript = (JavascriptExecutor) driver;
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		wait.until(browser -> !browser.findElements(BLOCKS).isEmpty());

		int before = driver.findElements(BLOCKS).size();
		wait.until(browser -> {
			javascript.executeScript("window.scrollTo(0, document.body.scrollHeight)");   // to the bottom
			return browser.findElements(BLOCKS).size() >= before + 2;
		});
		List<WebElement> blocks = driver.findElements(BLOCKS);
		assertThat(blocks.size()).isGreaterThanOrEqualTo(before + 2);

		// Back to the top, then the mouse wheel (after loading more, so the page is surely taller than the window).
		javascript.executeScript("window.scrollTo(0, 0)");
		new Actions(driver).scrollByAmount(0, 300).perform();
		wait.until(browser -> ((Number) javascript.executeScript("return window.scrollY")).longValue() > 0);

		// Scroll a given element into view. (Actions.scrollToElement does this with the wheel in
		// Chrome; Firefox refuses it for an element above the window, so JavaScript is used here.)
		WebElement first = blocks.get(0);
		javascript.executeScript("arguments[0].scrollIntoView({block: 'center'});", first);
		assertThat((Boolean) javascript.executeScript(
				"const r = arguments[0].getBoundingClientRect(); return r.bottom > 0 && r.top < window.innerHeight;", first))
				.isTrue();
	}
}
