package io.github.logeshlodi.testng.reporting;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.pages.LoginPage;
import io.github.logeshlodi.testng.support.BaseTest;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

/**
 * Allure with a browser: each user action is a step, and the test attaches a screenshot and the
 * page's HTML, so whoever reads the report sees what the browser saw. Signs in on
 * the-internet.herokuapp.com/login with the demo login that page prints for everyone (the local copy
 * in CI). Part of {@code suites/browser.xml}.
 */
@Feature("Sign in")
public class AllureBrowserTest extends BaseTest {

	static final String LOGIN_PAGE = "https://the-internet.herokuapp.com/login";

	@Test
	@Story("Valid login")
	@Severity(SeverityLevel.BLOCKER)
	public void signInAndAttachEvidence() {
		LoginPage loginPage = Allure.step("Open the login page",
				() -> new LoginPage(driver).open(page(LOGIN_PAGE, "theinternet/login.html")));
		Allure.step("Sign in with the demo login", () -> loginPage.signInAs("tomsmith", "SuperSecretPassword!"));
		Allure.step("Check that the secure area opened", () -> assertThat(loginPage.isSignedIn()).isTrue());

		byte[] screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES);
		Allure.attachment("Screenshot after sign-in", "image/png", new ByteArrayInputStream(screenshot),
				AttachmentOptions.withFileExtension(".png"));
		Allure.attachment("Page HTML", "text/html", driver.getPageSource(), AttachmentOptions.withFileExtension(".html"));
	}
}
