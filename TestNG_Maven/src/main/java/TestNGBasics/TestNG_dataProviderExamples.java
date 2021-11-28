package TestNGBasics;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class TestNG_dataProviderExamples {

	@DataProvider(name = "login" , parallel = true , indices = {0,2})
	//@DataProvider() /* name attribute is not mandatory, this case need to call method name in dataprovider attribute */
	public String[][] getdata() {
		
		String[][] data = new String[3][2];
		
		data[0][0] = "logesh@gmail.com";
		data[0][1] = "logesh@7";
		
		data[1][0] = "lodi@gmail.com";
		data[1][1] = "lodi@7";
		
		data[2][0] = "log@gmail.com";  //NullPointerException occurs if array index is duplicate
		data[2][1] = "log@7";
		
		return data;
		
	}
	

	@Test(dataProvider = "login" , dataProviderClass = TestNG_dataProviderExamples.class)
	//@Test(dataProvider = "getdata") /*Dataprovider attribute is mandatory we can call method name directly instead of name */
	public void login(String emailID, String pass) {
		// TODO Auto-generated method stub

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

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
