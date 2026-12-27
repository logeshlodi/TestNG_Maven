package io.github.logeshlodi.testng.challenges;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Picking a day in a table-based date picker, the way Kendo UI, jQuery UI and many other widget
 * libraries draw their calendars: open it, walk the cells, click the one whose text matches.
 *
 * <p>Modernized: {@code Thread.sleep} was replaced by an explicit wait; the old loop searched every
 * {@code //tr} on the page because the XPath started with {@code //} instead of {@code .//}.
 *
 * <p>Dec 2026: the Telerik Kendo demo changed its markup and is slow to load, so the test uses
 * jQuery UI's date picker demo ({@code jqueryui.com/resources/demos/datepicker/default.html}), the
 * best-known table-based picker: click the field, and the calendar is a
 * {@code table.ui-datepicker-calendar} with one link per day. It used to open a page that only
 * existed in the local practice site. Dec 2026 naming pass: the class, once
 * {@code DatePicker_KendoCalendar}, is now named for the topic.
 */
public class DatePickerTest extends BaseTest {

	@Test
	public void selectDateFromCalendar() {
		driver.get(page("https://jqueryui.com/resources/demos/datepicker/default.html", "jqueryui/datepicker-default.html"));
		driver.findElement(By.id("datepicker")).click();

		selectDay("11");

		// jQuery UI writes the date as MM/DD/YYYY, in the current month
		assertThat(driver.findElement(By.id("datepicker")).getDomProperty("value")).matches("\\d{2}/11/\\d{4}");
	}

	private void selectDay(String day) {
		WebElement calendar = new WebDriverWait(driver, Duration.ofSeconds(10))
				.until(ExpectedConditions.visibilityOfElementLocated(By.className("ui-datepicker-calendar")));

		// ".//" searches inside this table; "//" would search the whole page.
		List<WebElement> cells = calendar.findElements(By.xpath(".//td"));
		for (WebElement cell : cells) {
			if (cell.getText().equals(day)) {
				cell.findElement(By.tagName("a")).click();
				return;
			}
		}
		throw new IllegalArgumentException("Day not found in the calendar: " + day);
	}
}
