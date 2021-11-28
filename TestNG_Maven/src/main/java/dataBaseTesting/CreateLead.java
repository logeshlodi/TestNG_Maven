package dataBaseTesting;

import java.util.concurrent.TimeUnit;

import org.openqa.selenium.By;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class CreateLead {
@Test
	public void createLead() {
		ChromeDriver driver = new ChromeDriver();
		driver.get("http://leaftaps.com/opentaps");
		driver.manage().window().maximize();
		driver.manage().timeouts().implicitlyWait(30, TimeUnit.SECONDS);
		driver.findElement(By.id("username")).sendKeys("DemoSalesManager");
		driver.findElement(By.id("password")).sendKeys("crmsfa");
		driver.findElement(By.className("decorativeSubmit")).click();
		driver.findElement(By.linkText("CRM/SFA")).click();
		driver.findElement(By.linkText("Create Lead")).click();
		driver.findElement(By.id("createLeadForm_companyName")).sendKeys("TestLeaf");
		driver.findElement(By.id("createLeadForm_firstName")).sendKeys("Gopi");
		driver.findElement(By.id("createLeadForm_lastName")).sendKeys("J");
		driver.findElement(By.name("submitButton")).click();
		String leadName = driver.findElement(By.id("viewLead_companyName_sp")).getText();
		System.out.println(leadName);
		String leadID = leadName.replaceAll("\\D", "");
		System.out.println(leadID);		
		
		DataBaseConnection db = new DataBaseConnection();
		db.database(leadID);
		
	}
}





