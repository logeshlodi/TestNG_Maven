package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/** Reading a button's position, colour and size, and clicking a button that navigates. */
public class ButtonExamples extends BaseTest {

	@Test
	public void button() {
		driver.get(page("button.html"));

		// Get Position
		Point position = driver.findElement(By.id("position")).getLocation();
		System.out.printf("X Value is : %d  Y Value is : %d%n", position.getX(), position.getY());
		assertThat(position.getX()).isPositive();

		// Get Color: Chrome reports "rgba(144, 238, 144, 1)", Firefox "rgb(144, 238, 144)".
		String color = driver.findElement(By.id("color")).getCssValue("background-color");
		System.out.println("Color of the Button : " + color);
		assertThat(color).contains("144, 238, 144");

		// Get Size
		Dimension size = driver.findElement(By.id("size")).getSize();
		System.out.printf("Height is : %d  Width is : %d%n", size.getHeight(), size.getWidth());
		assertThat(size.getWidth()).isEqualTo(120);

		// Click Button: it takes us to the home page
		WebElement goHome = driver.findElement(By.xpath("//*[contains(text(),'Go')]"));
		goHome.click();
		assertThat(driver.getTitle()).isEqualTo("Practice site");
	}
}
