package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.openqa.selenium.By;
import org.openqa.selenium.NoSuchShadowRootException;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Shadow DOM: elements inside a web component's shadow root are hidden from normal locators.
 * Selenium 4 gives {@code getShadowRoot()}; find inside it with CSS selectors (XPath is not
 * supported inside a shadow root).
 *
 * <p>Dec 2026: runs on {@code www.selenium.dev/selenium/web/shadowRootPage.html}, the page the
 * Selenium project uses to test this feature, instead of a page that only existed in the local
 * practice site. Its custom element also has a check box written between its tags; the shadow
 * root replaces it on screen, which shows why the normal locator finds the wrong element.
 */
public class ShadowDomExamples extends BaseTest {

	@Test
	public void clickInsideShadowRoot() {
		driver.get(page("https://www.selenium.dev/selenium/web/shadowRootPage.html", "seleniumdev/shadowRootPage.html"));

		// A normal locator only sees the light DOM: this check box is in the page but not on screen.
		WebElement lightDomBox = driver.findElement(By.cssSelector("custom-checkbox-element input"));
		assertThat(lightDomBox.isDisplayed()).as("replaced on screen by the shadow root").isFalse();

		SearchContext shadow = driver.findElement(By.tagName("custom-checkbox-element")).getShadowRoot();
		WebElement box = shadow.findElement(By.cssSelector("input[type='checkbox']"));
		assertThat(box.isDisplayed()).isTrue();
		assertThat(box.isSelected()).isFalse();

		box.click();
		assertThat(box.isSelected()).isTrue();
		assertThat(lightDomBox.isSelected()).as("a different element").isFalse();
	}

	@Test
	public void elementWithoutShadowRoot() {
		driver.get(page("https://www.selenium.dev/selenium/web/shadowRootPage.html", "seleniumdev/shadowRootPage.html"));
		WebElement plain = driver.findElement(By.id("noShadowRoot"));
		assertThatThrownBy(plain::getShadowRoot).isInstanceOf(NoSuchShadowRootException.class);
	}
}
