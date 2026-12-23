package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/** Reading a web table: count rows, read a column, and find a cell by the text in another cell. */
public class WebTableExamples extends BaseTest {

	@Test
	public void readTable() {
		driver.get(page("table.html"));

		List<WebElement> rows = driver.findElements(By.cssSelector("#courses tbody tr"));
		assertThat(rows).hasSize(4);

		List<String> courses = driver.findElements(By.cssSelector("#courses tbody td:nth-child(1)"))
				.stream().map(WebElement::getText).toList();
		assertThat(courses).contains("Page Object Model");

		// XPath axes: the Hours cell in the row whose first cell is "Selenium WebDriver"
		String hours = driver.findElement(
				By.xpath("//table[@id='courses']//td[text()='Selenium WebDriver']/following-sibling::td[2]")).getText();
		assertThat(hours).isEqualTo("12");

		int totalHours = driver.findElements(By.cssSelector("#courses tbody td:nth-child(3)"))
				.stream().mapToInt(td -> Integer.parseInt(td.getText())).sum();
		assertThat(totalHours).isEqualTo(31);
	}
}
