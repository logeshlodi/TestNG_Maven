package io.github.logeshlodi.testng.driver;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.Site;

/**
 * Signing in with the keyword wrapper: every step is logged and screenshotted.
 *
 * <p>Dec 2026: signs in on the-internet.herokuapp.com/login with the demo login that page prints
 * ({@code tomsmith} / {@code SuperSecretPassword!}), instead of a page that only existed in the
 * local practice site.
 */
public class WrapperTest {

	private final GenericWrapper wrapper = new GenericWrapper();

	@Test
	public void signInWithWrapper() throws Exception {
		wrapper.launchBrowser(Site.page("https://the-internet.herokuapp.com/login", "theinternet/login.html"));
		wrapper.enterByName("username", "tomsmith");
		wrapper.enterByName("password", "SuperSecretPassword!");
		wrapper.clickByXpath("//button[@type='submit']");

		String flashMessage = new WebDriverWait(wrapper.driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(By.id("flash"))).getText();
		assertThat(flashMessage).startsWith("You logged into a secure area!");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		wrapper.quitBrowser();
	}
}
