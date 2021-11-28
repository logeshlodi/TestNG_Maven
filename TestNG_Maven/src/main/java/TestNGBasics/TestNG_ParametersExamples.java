package TestNGBasics;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.Parameters;
import org.testng.annotations.Test;

public class TestNG_ParametersExamples {

	WebDriver driver;

	@Parameters({ "emailId", "password", "browser" })
	@Test
	public void params(String emailID, String pass, String browser) {

		switch (browser) {
		case "chrome":

			driver = new ChromeDriver();
			break;

		case "firefox":

			driver = new FirefoxDriver();
			break;

		default:
			System.err.println("Browser is not defined");
			break;

		}

		// Maximize browser
		// driver.manage().window().maximize();

		// Load app
		driver.get("https://letcode.in/signin");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

		WebElement email = driver.findElement(By.name("email"));
		email.sendKeys(emailID);

		WebElement password = driver.findElement(By.name("password"));
		password.sendKeys(pass);

		WebElement clickLogin = driver.findElement(By.xpath("//button[text()='LOGIN']"));
		clickLogin.click();
		
		driver.quit();

		
	}

}
