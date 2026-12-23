package TestNG_Maven;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * The smallest browser test: open a page and check its title.
 *
 * <p>Modernized: {@code System.setProperty("webdriver.chrome.driver", "E:\\...")} pointed at one
 * laptop's driver file. Selenium Manager (built into Selenium 4.6+) finds or downloads the right
 * driver, so the line is gone. The browser now comes from {@link BaseTest}, and the page is the
 * practice site because toolsqa.com changed its title.
 */
public class SimpleTest extends BaseTest {

	@BeforeMethod
	public void beforeMethod() {
		System.out.println("Starting test");
	}

	@Test
	public void f() {
		driver.get(page("index.html"));
		assertThat(driver.getTitle()).isEqualTo("Practice site");
	}

	@AfterMethod
	public void afterMethod() {
		System.out.println("Finished test");
	}
}
