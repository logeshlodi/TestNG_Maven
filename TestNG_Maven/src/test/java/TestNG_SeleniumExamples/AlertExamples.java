package TestNG_SeleniumExamples;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.Test;

import java.time.Duration;

import support.BaseTest;

/**
 * JavaScript alerts: accept, dismiss, type into a prompt, and an HTML "sweet alert" that is NOT a
 * browser alert (find it like any other element).
 *
 * <p>Modernized: runs on the local practice site, waits for the alert instead of assuming it is
 * there, and asserts the outcome instead of only printing.
 */
public class AlertExamples extends BaseTest {

	@Test
	public void alert() {
		driver.get(page("alert.html"));
		WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

		driver.findElement(By.xpath("//*[text()='Alert Box']")).click();
		Alert simple = wait.until(ExpectedConditions.alertIsPresent());
		assertThat(simple.getText()).isEqualTo("I am an alert box!");
		simple.accept();

		driver.findElement(By.xpath("//*[text()='Confirm Box']")).click();
		wait.until(ExpectedConditions.alertIsPresent()).dismiss();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You pressed Cancel");

		driver.findElement(By.xpath("//*[text()='Prompt Box']")).click();
		Alert prompt = wait.until(ExpectedConditions.alertIsPresent());
		prompt.sendKeys("Hi");
		prompt.accept();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("You entered: Hi");

		driver.findElement(By.xpath("//*[text()='Line Breaks?']")).click();
		Alert lineBreak = wait.until(ExpectedConditions.alertIsPresent());
		assertThat(lineBreak.getText()).contains("\n");
		lineBreak.accept();

		// A "sweet alert" is plain HTML, so switchTo().alert() would throw NoAlertPresentException.
		driver.findElement(By.xpath("//*[text()='Sweet Alert']")).click();
		driver.findElement(By.xpath("//*[text()='OK']")).click();
		assertThat(driver.findElement(By.id("result")).getText()).isEqualTo("Sweet alert closed");
	}
}
