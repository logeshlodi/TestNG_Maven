package io.github.logeshlodi.testng.framework.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

/**
 * Page object for the sign-in page of the-internet.herokuapp.com ({@code /login}), written as a
 * <b>fluent</b> API: each action returns a page, so a test reads
 * {@code loginPage.open(url).signInAs(user, pass).message()}.
 *
 * <p>Dec 2026: the examples used to sign in on a page that only existed in this repository's local
 * practice site. They now sign in on the-internet's login page, a public practice page kept by
 * Sauce Labs; {@code tomsmith} / {@code SuperSecretPassword!} is the demo login that page prints
 * for everyone. The local copy ({@code theinternet/login.html}) has the same ids and messages.
 */
public class LoginPage extends BasePage {

	private static final By USERNAME_FIELD = By.id("username");
	private static final By PASSWORD_FIELD = By.id("password");
	private static final By LOGIN_BUTTON = By.cssSelector("#login button[type='submit']");
	private static final By FLASH_MESSAGE = By.id("flash");

	public LoginPage(WebDriver driver) {
		super(driver);
	}

	public LoginPage open(String url) {
		driver.get(url);
		visible(USERNAME_FIELD);
		return this;
	}

	public LoginPage signInAs(String username, String password) {
		type(USERNAME_FIELD, username);
		type(PASSWORD_FIELD, password);
		click(LOGIN_BUTTON);
		return this;
	}

	/** The message the site shows after a sign-in, without the "×" close link at its end. */
	public String message() {
		return visible(FLASH_MESSAGE).getText().replace("×", "").trim();
	}

	public boolean isSignedIn() {
		return message().startsWith("You logged into a secure area!");
	}
}
