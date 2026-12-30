package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.concurrent.ThreadLocalRandom;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Creating records in a business application with a data provider; {@code indices = {0, 3}} runs
 * only the first and last rows.
 *
 * <p>Live site only: runs in {@code live-sites.xml}, not in the fast CI suites (a whole application
 * has no local copy). "Admin" with "admin123" is the demo login OrangeHRM prints on its demo's
 * login page for everyone; the demo is reset regularly.
 *
 * <p>Dec 2026: this created leads in TestLeaf's Leaftaps CRM (opentaps). The live run failed there:
 * the CRM's "Create Lead" link sends you back to "My Home", and its pages often took more than a
 * minute to load in CI. The same lesson (sign in, open a menu, fill a create form, save, check the
 * saved record) now runs on OrangeHRM's public demo, adding an employee: company, first and last
 * name became first, middle and last name. Dec 2026 naming pass: the class, once
 * {@code CreateLeadWithDataProvider_indices}, is now named for what it does.
 *
 * <p>Many people use the demo at once, so the "next free" Employee Id the form suggests can be
 * taken by someone else before you save ("Employee Id already exists"). The test types its own
 * unique id instead ({@link #uniqueEmployeeId()}), the usual fix for shared test environments.
 */
public class CreateEmployeeDataProviderTest extends BaseTest {

	static final String ORANGEHRM_LOGIN = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

	@Test(dataProvider = "fetchData", groups = "live")
	public void createEmployee(String firstName, String middleName, String lastName) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get(ORANGEHRM_LOGIN);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
		driver.findElement(By.name("password")).sendKeys("admin123");
		driver.findElement(By.cssSelector("button[type='submit']")).click();

		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Add Employee']"))).click();

		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("firstName"))).sendKeys(firstName);
		driver.findElement(By.name("middleName")).sendKeys(middleName);
		driver.findElement(By.name("lastName")).sendKeys(lastName);
		String employeeId = uniqueEmployeeId();
		typeOver(driver.findElement(EMPLOYEE_ID), employeeId);
		clickSaveWhenReady(wait);

		// Saving opens the new employee's "Personal Details", which loads the name a moment later.
		wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails/empNumber/"));
		wait.until(ExpectedConditions.attributeToBe(By.name("firstName"), "value", firstName));
		assertThat(driver.findElement(By.name("lastName")).getDomProperty("value")).isEqualTo(lastName);
		assertThat(driver.findElement(EMPLOYEE_ID).getDomProperty("value")).isEqualTo(employeeId);
	}

	/** The overlay OrangeHRM puts over a form while it talks to the server. */
	public static final By FORM_LOADER = By.cssSelector(".oxd-form-loader");

	/**
	 * Clicks Save once the form is free. Typing the id makes the form check it on the server and cover
	 * itself with a loading overlay for a moment; a click on Save during that time lands on the overlay
	 * (ElementClickInterceptedException, seen in the nightly run on Dec 28 2026). So wait it out first.
	 */
	public static void clickSaveWhenReady(WebDriverWait wait) {
		wait.until(ExpectedConditions.invisibilityOfElementLocated(FORM_LOADER));
		wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("button[type='submit']"))).click();
	}

	/** The input after the "Employee Id" label, on the add form and on the saved record. */
	public static final By EMPLOYEE_ID = By.xpath("//label[text()='Employee Id']/../following-sibling::div//input");

	/** "TNG" and 7 random digits: 10 characters, OrangeHRM's limit, and very unlikely to be taken. */
	public static String uniqueEmployeeId() {
		return "TNG" + ThreadLocalRandom.current().nextInt(1_000_000, 10_000_000);
	}

	/** Replaces a field's text. Select all and type, because the page's framework may not notice clear(). */
	public static void typeOver(WebElement field, String text) {
		field.sendKeys(Keys.chord(Keys.CONTROL, "a"), text);
	}

	@DataProvider(name = "fetchData", indices = { 0, 3 })
	public Object[][] employeeNames() {
		return new Object[][] {
				{ "Gopinath", "TestLeaf", "Jayakumar" },
				{ "Sarath", "TestLeaf", "M" },
				{ "Koushik", "TestLeaf", "M" },
				{ "Gayathri", "TestLeaf", "M" },
		};
	}
}
