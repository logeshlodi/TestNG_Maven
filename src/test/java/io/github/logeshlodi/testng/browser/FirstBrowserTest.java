package io.github.logeshlodi.testng.browser;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * The smallest browser test: open a page and check its title.
 *
 * <p>Modernized: {@code System.setProperty("webdriver.chrome.driver", "E:\\...")} pointed at one
 * laptop's driver file. Selenium Manager (built into Selenium 4.6+) finds or downloads the right
 * driver, so the line is gone. The browser now comes from {@link BaseTest}.
 *
 * <p>Dec 2026: opens the home page of the-internet.herokuapp.com, a practice site kept by Sauce
 * Labs, instead of a page that only existed in the local practice site (toolsqa.com, the original
 * page, changed its title and now shows adverts).
 */
public class FirstBrowserTest extends BaseTest {

	@BeforeMethod
	public void beforeMethod() {
		System.out.println("Starting test");
	}

	@Test
	public void homePageTitle() {
		driver.get(page("https://the-internet.herokuapp.com/", "theinternet/index.html"));
		assertThat(driver.getTitle()).isEqualTo("The Internet");
	}

	@AfterMethod
	public void afterMethod() {
		System.out.println("Finished test");
	}
}
