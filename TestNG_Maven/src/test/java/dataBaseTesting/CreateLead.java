package dataBaseTesting;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * UI plus database check: create a lead in the Leaftaps CRM, read its id from the page, then look
 * it up in the database ({@link DataBaseConnection}, which needs DB_URL, DB_USER and DB_PASSWORD).
 *
 * <p>Live site: runs in {@code live-sites.xml}. {@code DataBaseConnectionTest} shows the database
 * half offline against an in-memory H2 database.
 */
public class CreateLead extends BaseTest {

	@Test(groups = "live")
	public void createLead() {
		driver.get("http://leaftaps.com/opentaps");
		driver.findElement(By.id("username")).sendKeys("DemoSalesManager");
		driver.findElement(By.id("password")).sendKeys("crmsfa");
		driver.findElement(By.className("decorativeSubmit")).click();
		driver.findElement(By.linkText("CRM/SFA")).click();
		driver.findElement(By.linkText("Create Lead")).click();
		driver.findElement(By.id("createLeadForm_companyName")).sendKeys("TestLeaf");
		driver.findElement(By.id("createLeadForm_firstName")).sendKeys("Gopi");
		driver.findElement(By.id("createLeadForm_lastName")).sendKeys("J");
		driver.findElement(By.name("submitButton")).click();

		String companyAndId = driver.findElement(By.id("viewLead_companyName_sp")).getText(); // "TestLeaf (10123)"
		String leadId = companyAndId.replaceAll("\\D", "");
		System.out.println("Lead id: " + leadId);
		assertThat(leadId).isNotEmpty();

		new DataBaseConnection().database(leadId);
	}
}
