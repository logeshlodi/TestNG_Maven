package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Reading a web table: count rows, read a column, and find a cell by the text in another cell.
 *
 * <p>Dec 2026: runs on the first table of the-internet.herokuapp.com/tables (Last Name, First Name,
 * Email, Due, Web Site, Action), a public practice table, instead of a course table that only
 * existed in the local practice site. The sum is now of the "Due" amounts.
 */
public class WebTableExamples extends BaseTest {

	@Test
	public void readTable() {
		driver.get(page("https://the-internet.herokuapp.com/tables", "theinternet/tables.html"));

		List<WebElement> rows = driver.findElements(By.cssSelector("#table1 tbody tr"));
		assertThat(rows).hasSize(4);

		List<String> lastNames = driver.findElements(By.cssSelector("#table1 tbody td:nth-child(1)"))
				.stream().map(WebElement::getText).toList();
		assertThat(lastNames).contains("Doe");

		// XPath axes: the Due cell (3 cells on) in the row whose first cell is "Bach"
		String due = driver.findElement(
				By.xpath("//table[@id='table1']//td[text()='Bach']/following-sibling::td[3]")).getText();
		assertThat(due).isEqualTo("$51.00");

		double totalDue = driver.findElements(By.cssSelector("#table1 tbody td:nth-child(4)"))
				.stream().mapToDouble(td -> Double.parseDouble(td.getText().replace("$", ""))).sum();
		assertThat(totalDue).isEqualTo(251.0);
	}
}
