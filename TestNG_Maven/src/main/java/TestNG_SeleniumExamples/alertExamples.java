package TestNG_SeleniumExamples;

import java.time.Duration;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class alertExamples {
	
    @Test
	public void alert() {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		//driver.get("https://jqueryui.com/tooltip/");
		
		driver.get("http://www.leafground.com/pages/Alert.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement alertBox = driver.findElement(By.xpath("//*[text()='Alert Box']"));
		alertBox.click();
		
		Alert acceptAlert = driver.switchTo().alert();
		acceptAlert.accept();
		
		WebElement confirmBox = driver.findElement(By.xpath("//*[text()='Confirm Box']"));
		confirmBox.click();
		
		Alert dismissAlert = driver.switchTo().alert();
		dismissAlert.dismiss();
		
		WebElement promptBox = driver.findElement(By.xpath("//*[text()='Prompt Box']"));
		promptBox.click();
		
		Alert enterPromptAlert = driver.switchTo().alert();
		enterPromptAlert.sendKeys("Hi");
		enterPromptAlert.accept();
		
		WebElement alertBreakBox = driver.findElement(By.xpath("//*[text()='Line Breaks?']"));
		alertBreakBox.click();
		
		Alert linkBreak = driver.switchTo().alert();
		linkBreak.accept();
		
		WebElement sweetAlert = driver.findElement(By.xpath("//*[text()='Sweet Alert']"));
		sweetAlert.click();
		
		WebElement clickOK = driver.findElement(By.xpath("//*[text()='OK']"));
		clickOK.click();
		
		driver.quit();
	}

}
