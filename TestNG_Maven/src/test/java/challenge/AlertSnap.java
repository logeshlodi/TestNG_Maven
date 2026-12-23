package challenge;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.time.Duration;

import javax.imageio.ImageIO;

import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.SkipException;
import org.testng.annotations.Test;

import framework.DriverFactory;
import support.BaseTest;

/**
 * Interview puzzle: how do you take a screenshot while a JavaScript alert is open?
 *
 * <p>WebDriver's own screenshot fails with {@code UnhandledAlertException} while an alert is open,
 * because the alert blocks the page. {@link Robot} captures the whole screen at the operating-system
 * level instead. That needs a real, visible browser on this machine, so the test skips itself in
 * headless runs, on a Grid and on CI servers without a display.
 *
 * <p>Modernized: the IRCTC agent-login page it used has changed; the practice site's alert page
 * shows the same behaviour.
 */
public class AlertSnap extends BaseTest {

	@Test
	public void alertSnap() throws Exception {
		if (DriverFactory.headless() || DriverFactory.remote() || GraphicsEnvironment.isHeadless()) {
			throw new SkipException("Needs a visible local browser and a screen (run with HEADLESS=false)");
		}
		driver.get(page("alert.html"));
		driver.findElement(By.xpath("//*[text()='Alert Box']")).click();
		new WebDriverWait(driver, Duration.ofSeconds(5)).until(ExpectedConditions.alertIsPresent());

		BufferedImage image = new Robot().createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
		File target = new File("target/screenshots/Alert.png");
		Files.createDirectories(target.getParentFile().toPath());
		ImageIO.write(image, "png", target);
		driver.switchTo().alert().accept();
		System.out.println("Saved " + target);
	}
}
