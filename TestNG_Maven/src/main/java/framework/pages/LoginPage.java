package framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the practice site's sign-in page, written as a <b>fluent</b> API: each action
 * returns a page, so a test reads {@code loginPage.open(url).signInAs(user, pass).message()}.
 */
public class LoginPage extends BasePage {

	private static final By EMAIL = By.name("email");
	private static final By PASSWORD = By.name("password");
	private static final By LOGIN = By.xpath("//button[text()='LOGIN']");
	private static final By MESSAGE = By.id("message");

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public LoginPage open(String url) {
		driver.get(url);
		visible(EMAIL);
		return this;
	}

	public LoginPage signInAs(String email, String password) {
		type(EMAIL, email);
		type(PASSWORD, password);
		click(LOGIN);
		return this;
	}

	public String message() {
		return visible(MESSAGE).getText();
	}

	public boolean isSignedIn() {
		return message().startsWith("Welcome");
	}
}
