package dataBaseTesting;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * UI plus database check: create a lead in the Leaftaps CRM, read its id from the page, then look
 * it up in the database ({@link DataBaseConnection}, which needs DB_URL, DB_USER and DB_PASSWORD).
 *
 * <p>Live site: runs in {@code live-sites.xml}. {@code DataBaseConnectionTest} shows the database
 * half offline against an in-memory H2 database.
 *
 * <p>Dec 2026: the live run failed because the CRM's pages load slowly and the test looked for
 * the next link or field before the page had it. Each step now waits for what it needs.
 */
public class CreateLead extends BaseTest {

	@Test(groups = "live")
	public void createLead() {
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
		driver.get("https://leaftaps.com/opentaps/control/main");
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("username"))).sendKeys("DemoSalesManager");
		driver.findElement(By.id("password")).sendKeys("crmsfa");
		driver.findElement(By.className("decorativeSubmit")).click();
		wait.until(ExpectedConditions.elementToBeClickable(By.partialLinkText("CRM/SFA"))).click();
		System.out.println("DIAG after CRM/SFA: " + driver.getCurrentUrl() + " windows=" + driver.getWindowHandles().size());
		for (org.openqa.selenium.WebElement a : driver.findElements(By.xpath("//a[contains(.,'Lead')]"))) {
			System.out.println("DIAG link '" + a.getText() + "' href=" + a.getDomAttribute("href") + " target=" + a.getDomAttribute("target") + " shown=" + a.isDisplayed());
		}
		wait.until(ExpectedConditions.elementToBeClickable(By.linkText("Create Lead"))).click();
		System.out.println("DIAG after Create Lead: " + driver.getCurrentUrl() + " windows=" + driver.getWindowHandles().size() + " title=" + driver.getTitle());
		driver.get("https://leaftaps.com/crmsfa/control/leadsMain");
		System.out.println("DIAG leadsMain: " + driver.getCurrentUrl() + " title=" + driver.getTitle() + " text=" + driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").substring(0, 200));
		driver.get("https://leaftaps.com/crmsfa/control/createLeadForm");
		System.out.println("DIAG createLeadForm: " + driver.getCurrentUrl() + " title=" + driver.getTitle() + " forms=" + driver.findElements(By.tagName("form")).size() + " text=" + driver.findElement(By.tagName("body")).getText().replaceAll("\\s+", " ").substring(0, 300));
		for (org.openqa.selenium.WebElement f : driver.findElements(By.cssSelector("form, input[id^='createLead']"))) {
			System.out.println("DIAG el " + f.getTagName() + " id=" + f.getDomAttribute("id") + " name=" + f.getDomAttribute("name"));
		}
		wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("createLeadForm_companyName"))).sendKeys("TestLeaf");
		driver.findElement(By.id("createLeadForm_firstName")).sendKeys("Gopi");
		driver.findElement(By.id("createLeadForm_lastName")).sendKeys("J");
		driver.findElement(By.name("submitButton")).click();

		String companyAndId = wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("viewLead_companyName_sp"))).getText(); // "TestLeaf (10123)"
		String leadId = companyAndId.replaceAll("\\D", "");
		System.out.println("Lead id: " + leadId);
		assertThat(leadId).isNotEmpty();

		new DataBaseConnection().database(leadId);
	}
}
