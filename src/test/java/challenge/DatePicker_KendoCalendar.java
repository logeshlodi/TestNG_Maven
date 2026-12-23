package challenge;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import support.BaseTest;

/**
 * Picking a day in a table-based date picker, the way Kendo UI, jQuery UI and many other widget
 * libraries draw their calendars: open it, walk the cells, click the one whose text matches.
 *
 * <p>Modernized: the Telerik Kendo demo page changed its markup and is slow to load, so the practice
 * site's calendar (same idea, same {@code k-content} class) is used; {@code Thread.sleep} was
 * replaced by an explicit wait; the old loop searched every {@code //tr} on the page because the
 * XPath started with {@code //} instead of {@code .//}.
 */
public class DatePicker_KendoCalendar extends BaseTest {

	@Test
	public void selectDateFromCalendar() {
		driver.get(page("calendar.html"));
		driver.findElement(By.id("open")).click();

		selectDay("11");

		assertThat(driver.findElement(By.id("date")).getDomProperty("value")).isEqualTo("2026-01-11");
	}

	private void selectDay(String day) {
		WebElement table = new WebDriverWait(driver, Duration.ofSeconds(5))
				.until(ExpectedConditions.visibilityOfElementLocated(By.className("k-content")));

		// ".//" searches inside this table; "//" would search the whole page.
		List<WebElement> cells = table.findElements(By.xpath(".//td"));
		for (WebElement cell : cells) {
			if (cell.getText().equals(day)) {
				cell.findElement(By.tagName("a")).click();
				return;
			}
		}
		throw new IllegalArgumentException("Day not found in the calendar: " + day);
	}
}
