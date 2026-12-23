package myDriver;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

import support.LocalSite;

/** Signing in with the keyword wrapper: every step is logged and screenshotted. */
public class WrapperExamples {

	private final GenericWrapper wrapper = new GenericWrapper();

	@Test
	public void signInWithWrapper() throws Exception {
		wrapper.launchBrowser(LocalSite.page("login.html"));
		wrapper.enterByName("email", "learner@example.com");
		wrapper.enterByName("password", "secret-demo");
		wrapper.clickByXpath("//button[text()='LOGIN']");

		assertThat(wrapper.driver.findElement(By.id("message")).getText()).isEqualTo("Welcome, learner@example.com");
	}

	@AfterMethod(alwaysRun = true)
	public void quit() {
		wrapper.quitBrowser();
	}
}
