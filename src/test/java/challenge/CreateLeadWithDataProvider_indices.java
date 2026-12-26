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
 * Creating leads in TestLeaf's public Leaftaps CRM with a data provider; {@code indices = {0, 3}}
 * runs only the first and last rows.
 *
 * <p>Live site only: runs in {@code live-sites.xml}, not in the fast CI suites. "DemoSalesManager"
 * with "crmsfa" is the public practice login TestLeaf publishes for this site.
 *
 * <p>Dec 2026: the live run failed because the CRM's pages load slowly and the test looked for
 * the next link or field before the page had it. Each step now waits for what it needs.
 */
public class CreateLeadWithDataProvider_indices extends BaseTest {

	@Test(dataProvider = "fetchData", groups = "live")
	public void createLead(String cName, String fName, String lName) {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get("https://leaftaps.com/opentaps/control/main");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("DemoSalesManager");
		driver.findElement(By.id("password")).sendKeys("crmsfa");
		driver.findElement(By.className("decorativeSubmit")).click();

		wait.until(ExpectedConditions.elementToBeClickable(By.partialLinkText("CRM/SFA"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Leads"))).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Create Lead"))).click();

		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("createLeadForm_companyName"))).sendKeys(cName);
		driver.findElement(By.id("createLeadForm_firstName")).sendKeys(fName);
		driver.findElement(By.id("createLeadForm_lastName")).sendKeys(lName);
		driver.findElement(By.name("submitButton")).click();

		assertThat(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("viewLead_firstName_sp"))).getText())
				.isEqualTo(fName);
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
