package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.ElementClickInterceptedException;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * A table that shows one page at a time: read every page by pressing Next until it is disabled,
 * change the page size, search, and sort by clicking a column header. After each click wait for
 * the table to change; the old rows are gone (stale), so find them again.
 *
 * <p>Dec 2026: new example (coverage round), on letcode.in/advancedtable (universities, 5 rows a
 * page). For a table that shows everything at once see {@link WebTableTest}.
 */
public class PaginatedTableTest extends BaseTest {

	private static final String TABLE_PAGE = "https://letcode.in/advancedtable";
	private static final By ROWS = By.cssSelector("#advancedtable tbody tr");
	private static final By FIRST_NUMBER = By.cssSelector("#advancedtable tbody tr:first-child td:first-child");
	private static final By NEXT = By.xpath("//button[normalize-space()='Next']");

	private WebDriverWait openTable() {
		driver.get(page(TABLE_PAGE, "letcode/advancedtable.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
		wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 5));
		return wait;
	}

	private List<String> column(int index) {
		return driver.findElements(By.cssSelector("#advancedtable tbody td:nth-child(" + index + ")")).stream()
				.map(WebElement::getText).toList();
	}

	@Test
	public void readEveryPage() {
		WebDriverWait wait = openTable();
		List<Integer> numbers = new ArrayList<>();
		for (int pageNumber = 1; pageNumber <= 100; pageNumber++) {
			column(1).forEach(number -> numbers.add(Integer.parseInt(number.trim())));
			WebElement next = driver.findElement(NEXT);
			if (!next.isEnabled()) {
				break;   // last page
			}
			String firstBefore = driver.findElement(FIRST_NUMBER).getText();
			clickInView(driver, next);
			wait.until(ExpectedConditions.not(ExpectedConditions.textToBe(FIRST_NUMBER, firstBefore)));
		}
		assertThat(numbers).hasSizeGreaterThan(10);
		assertThat(numbers).startsWith(1, 2, 3, 4, 5, 6);
		assertThat(numbers).doesNotHaveDuplicates().isSorted();
	}

	@Test
	public void changeThePageSizeAndSearch() {
		WebDriverWait wait = openTable();
		new Select(driver.findElement(By.xpath("//span[normalize-space()='Show']/following-sibling::select[1]"))).selectByVisibleText("10");
		wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 10));

		driver.findElement(By.cssSelector("input[type='search']")).sendKeys("Aberdeen");
		wait.until(ExpectedConditions.numberOfElementsToBe(ROWS, 1));
		assertThat(column(2)).containsExactly("University of Aberdeen");
	}

	@Test
	public void sortByClickingAHeader() {
		WebDriverWait wait = openTable();
		List<String> before = column(2);
		clickInView(driver, driver.findElement(By.xpath("//table[@id='advancedtable']//th[starts-with(normalize-space(),'UNIVERSITY NAME')]")));
		wait.ignoring(StaleElementReferenceException.class).until(browser -> !column(2).equals(before));

		List<String> after = column(2);
		boolean ascending = after.equals(after.stream().sorted(String.CASE_INSENSITIVE_ORDER).toList());
		boolean descending = after.equals(after.stream().sorted(String.CASE_INSENSITIVE_ORDER.reversed()).toList());
		assertThat(ascending || descending).as("names in order: %s", after).isTrue();
	}

	/**
	 * Scrolls the element to the middle of the window, then clicks it. The live page can have a bar
	 * lying over the bottom of the window; if one still takes the click, the click is sent with
	 * JavaScript as a last resort (a user would scroll the bar away).
	 */
	private static void clickInView(WebDriver driver, WebElement element) {
		JavascriptExecutor javascript = (JavascriptExecutor) driver;
		javascript.executeScript("arguments[0].scrollIntoView({block: 'center'});", element);
		try {
			element.click();
		} catch (ElementClickInterceptedException e) {
			javascript.executeScript("arguments[0].click();", element);
		}
	}
}
