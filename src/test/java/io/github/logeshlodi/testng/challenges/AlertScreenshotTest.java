package io.github.logeshlodi.testng.challenges;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.time.Duration;

import javax.imageio.ImageIO;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Interview puzzle: how do you take a screenshot while a JavaScript alert is open?
 *
 * <p>WebDriver's own screenshot fails with {@code UnhandledAlertException} while an alert is open,
 * because the alert blocks the page. {@link Robot} captures the whole screen at the operating-system
 * level instead. That needs a real, visible browser on this machine, so the test skips itself in
 * headless runs, on a Grid and on CI servers without a display.
 *
 * <p>Modernized: the IRCTC agent-login page it used has changed.
 *
 * <p>Dec 2026: opens the alert on the-internet.herokuapp.com/javascript_alerts instead of a page
 * that only existed in the local practice site, and CI now really runs it: {@code desktop.xml} on
 * a virtual screen (Xvfb) with a visible browser. Before, it was skipped in every CI run.
 */
public class AlertScreenshotTest extends BaseTest {

	@Test
	public void screenshotWithAlertOpen() throws Exception {
		if (DriverFactory.headless() || DriverFactory.remote() || GraphicsEnvironment.isHeadless()) {
			throw new SkipException("Needs a visible local browser and a screen (run with HEADLESS=false)");
		}
		driver.get(page("https://the-internet.herokuapp.com/javascript_alerts", "theinternet/javascript_alerts.html"));
		driver.findElement(By.xpath("//button[text()='Click for JS Alert']")).click();
		new WebDriverWait(driver, Duration.ofSeconds(10)).until(ExpectedConditions.alertIsPresent());

		BufferedImage screenImage = new Robot().createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
		File screenshotFile = new File("target/screenshots/Alert.png");
		Files.createDirectories(screenshotFile.getParentFile().toPath());
		ImageIO.write(screenImage, "png", screenshotFile);
		driver.switchTo().alert().accept();
		System.out.println("Saved " + screenshotFile);
		assertThat(screenshotFile.toPath()).isNotEmptyFile();
		assertThat(screenImage.getWidth()).isPositive();
	}
}
