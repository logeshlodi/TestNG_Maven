package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import support.BaseTest;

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
 * name became first, middle and last name. The class keeps its name so the roadmap still finds it.
 */
public class CreateLeadWithDataProvider_indices extends BaseTest {

	static final String ORANGEHRM_LOGIN = "https://opensource-demo.orangehrmlive.com/web/index.php/auth/login";

	@Test(dataProvider = "fetchData", groups = "live")
	public void createLead(String fName, String mName, String lName) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get(ORANGEHRM_LOGIN);
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
		driver.findElement(By.name("password")).sendKeys("admin123");
		driver.findElement(By.cssSelector("button[type='submit']")).click();

		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Add Employee']"))).click();

		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("firstName"))).sendKeys(fName);
		driver.findElement(By.name("middleName")).sendKeys(mName);
		driver.findElement(By.name("lastName")).sendKeys(lName);
		driver.findElement(By.cssSelector("button[type='submit']")).click();

		// Saving opens the new employee's "Personal Details", which loads the name a moment later.
		wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails/empNumber/"));
		wait.until(ExpectedConditions.attributeToBe(By.name("firstName"), "value", fName));
		assertThat(driver.findElement(By.name("lastName")).getDomProperty("value")).isEqualTo(lName);
	}

	@DataProvider(name = "fetchData", indices = { 0, 3 })
	public Object[][] getData() {
		return new Object[][] {
				{ "Gopinath", "TestLeaf", "Jayakumar" },
				{ "Sarath", "TestLeaf", "M" },
				{ "Koushik", "TestLeaf", "M" },
				{ "Gayathri", "TestLeaf", "M" },
		};
	}
}
