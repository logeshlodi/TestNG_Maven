package dataBaseTesting;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import challenge.CreateLeadWithDataProvider_indices;
import support.BaseTest;

/**
 * UI plus database check: create a record in a business application, read its id from the page,
 * then look it up in the database ({@link DataBaseConnection}, which needs DB_URL, DB_USER and
 * DB_PASSWORD, and only prints a hint without them).
 *
 * <p>Live site: runs in {@code live-sites.xml}. {@code DataBaseConnectionTest} shows the database
 * half offline against an in-memory H2 database.
 *
 * <p>Dec 2026: this created a lead in TestLeaf's Leaftaps CRM. The live run failed there: the
 * CRM's "Create Lead" link sends you back to "My Home", and its pages often took more than a
 * minute to load in CI. It now adds an employee on OrangeHRM's public demo (demo login "Admin" /
 * "admin123", printed on its login page) and reads the saved record's "Employee Id" from the page.
 * Many people use the demo at once, so the id the form suggests can be taken before you save; the
 * test types a unique one (see {@code CreateLeadWithDataProvider_indices}). The
 * database half is unchanged: point DB_URL at your own application's database and adapt the
 * query in {@link DataBaseConnection}; nobody can reach the demo's database.
 */
public class CreateLead extends BaseTest {

	@Test(groups = "live")
	public void createLead() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get("https://opensource-demo.orangehrmlive.com/web/index.php/auth/login");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("username"))).sendKeys("Admin");
		driver.findElement(By.name("password")).sendKeys("admin123");
		driver.findElement(By.cssSelector("button[type='submit']")).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//span[text()='PIM']"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//a[text()='Add Employee']"))).click();
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.name("firstName"))).sendKeys("Gopi");
		driver.findElement(By.name("lastName")).sendKeys("J");

		CreateLeadWithDataProvider_indices.typeOver(driver.findElement(CreateLeadWithDataProvider_indices.EMPLOYEE_ID),
				CreateLeadWithDataProvider_indices.uniqueEmployeeId());
		driver.findElement(By.cssSelector("button[type='submit']")).click();

		// The saved record's page: read its id from the page, as you would a new lead's or order's.
		wait.until(ExpectedConditions.urlContains("/pim/viewPersonalDetails/empNumber/"));
		wait.until(ExpectedConditions.attributeToBe(By.name("firstName"), "value", "Gopi"));
		String employeeId = wait.until(d -> {
			String value = d.findElement(CreateLeadWithDataProvider_indices.EMPLOYEE_ID).getDomProperty("value");
			return value == null || value.isBlank() ? null : value;
		});
		System.out.println("Employee id: " + employeeId);
		assertThat(employeeId).startsWith("TNG");

		new DataBaseConnection().database(employeeId);
	}
}
