package TestNG_SeleniumExamples;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.annotations.Test;

public class buttonExamples {
	
	
    @Test
	public void button() {
		// TODO Auto-generated method stub

		WebDriver driver = new ChromeDriver();

		// Maximize browser
		driver.manage().window().maximize();

		// Load app
		driver.get("http://www.leafground.com/pages/Button.html");

		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

		//Click Button
		WebElement buttonClick = driver.findElement(By.xpath("//*[contains(text(),'Go')]"));
		buttonClick.click();

		WebElement navigateToButton = driver.findElement(By.xpath("//*[@alt='Buttons']"));
		navigateToButton.click();

		//Get Position
		WebElement getPosition = driver.findElement(By.id("position"));
		Point position = getPosition.getLocation();
		int x = position.getX();
		int y = position.getY();
		System.out.printf("X Value is : %d  Y Value is : %d",x,y);
		System.out.println("");

		//Get Color
		WebElement getColor = driver.findElement(By.id("color"));
		String color = getColor.getCssValue("background-color");
		System.out.println("Color of the Button : "+color);

		//Get Size
		WebElement buttonSize = driver.findElement(By.id("size"));
		int height = buttonSize.getSize().getHeight();
		int width = buttonSize.getSize().getWidth();
		System.out.printf("Height is : %d  Width is : %d",height,width);
		System.out.println("");


		driver.quit();


	}

}
