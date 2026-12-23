package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Creating leads in TestLeaf's public Leaftaps CRM with a data provider; {@code indices = {0, 3}}
 * runs only the first and last rows.
 *
 * <p>Live site: runs in {@code live-sites.xml}, not in the offline CI suites. "DemoSalesManager"
 * with "crmsfa" is the public practice login TestLeaf publishes for this site.
 */
public class CreateLeadWithDataProvider_indices extends BaseTest {

	@Test(dataProvider = "fetchData", groups = "live")
	public void createLead(String cName, String fName, String lName) {
		driver.get("http://leaftaps.com/opentaps");
		driver.findElement(By.id("username")).sendKeys("DemoSalesManager");
		driver.findElement(By.id("password")).sendKeys("crmsfa");
		driver.findElement(By.className("decorativeSubmit")).click();

		driver.findElement(By.linkText("CRM/SFA")).click();
		driver.findElement(By.linkText("Leads")).click();
		driver.findElement(By.linkText("Create Lead")).click();

		driver.findElement(By.id("createLeadForm_companyName")).sendKeys(cName);
		driver.findElement(By.id("createLeadForm_firstName")).sendKeys(fName);
		driver.findElement(By.id("createLeadForm_lastName")).sendKeys(lName);
		driver.findElement(By.name("submitButton")).click();

		assertThat(driver.findElement(By.id("viewLead_firstName_sp")).getText()).isEqualTo(fName);
	}

	@DataProvider(name = "fetchData", indices = { 0, 3 })
	public Object[][] getData() {
		return new Object[][] {
				{ "TestLeaf", "Gopinath", "Jayakumar" },
				{ "TestLeaf", "Sarath", "M" },
				{ "TestLeaf", "Koushik", "M" },
				{ "TestLeaf", "Gayathri", "M" },
		};
	}
}
