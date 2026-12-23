package TestNG_SeleniumExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class editFieldsExamples {

	@Test
	public void editFields() {
		// TODO Auto-generated method stub
		
		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/Edit.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		
		WebElement email = driver.findElement(By.id("email"));
		email.sendKeys("learner@example.com");
		
		WebElement appendText = driver.findElement(By.xpath("//input[contains(@value,'Append')]"));
		appendText.sendKeys("Text"+Keys.TAB);
		
		WebElement getText = driver.findElement(By.xpath("//input[contains(@value,'TestLeaf')]"));
		String text = getText.getAttribute("value");
		System.out.println("Get the Text in Textbox : "+text);
		
		WebElement clearText = driver.findElement(By.xpath("//input[contains(@value,'Clear')]"));
		clearText.clear();
		
		WebElement disabledText = driver.findElement(By.xpath("//label[starts-with(text(),'Confirm')]"));
		boolean textBoxDisable = disabledText.isEnabled();
		System.out.println("Text Disable is : "+textBoxDisable);
		
		driver.quit();


	}
	
	

}
