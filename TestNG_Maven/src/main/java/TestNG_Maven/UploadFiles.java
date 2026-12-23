package TestNG_Maven;

import java.net.URI;
import java.io.File;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

/**
 * File upload three ways: local Chrome, local Firefox, and a remote browser on BrowserStack.
 *
 * <p>Key idea: an {@code <input type="file">} accepts a file path through {@code sendKeys}. On a
 * remote browser the path must exist on the remote machine, so {@link LocalFileDetector} uploads the
 * local file to the Grid or cloud node first.
 *
 * <p>What changed and why: {@code setHeadless(true)} was removed from Selenium 4, so headless is the
 * {@code --headless=new} argument; DesiredCapabilities became browser options plus a vendor block
 * ({@code bstack:options}); the copyrighted GIFs were replaced with small images made for this repo.
 */
public class UploadFiles {

	private static final String UPLOAD_PAGE = "https://the-internet.herokuapp.com/upload";

	@Test
	public void uploadWithHeadlessChrome() {
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new");
		RemoteWebDriver driver = new ChromeDriver(options);
		try {
			upload(driver);
		} finally {
			driver.quit();
		}
	}

	@Test(enabled = false, description = "Same flow in Firefox; enable it when Firefox is installed")
	public void uploadWithFirefox() {
		RemoteWebDriver driver = new FirefoxDriver();
		try {
			upload(driver);
		} finally {
			driver.quit();
		}
	}

	@Test
	public void uploadOnBrowserStack() throws Exception {
		if (!Cred.available()) {
			throw new SkipException("Set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY to run on BrowserStack");
		}
		ChromeOptions options = new ChromeOptions();
		Map<String, Object> bstack = new HashMap<>();
		bstack.put("os", "Windows");
		bstack.put("osVersion", "11");
		bstack.put("userName", Cred.username());
		bstack.put("accessKey", Cred.accessKey());
		bstack.put("sessionName", "TestNG_Maven file upload");
		options.setCapability("bstack:options", bstack);

		RemoteWebDriver driver = new RemoteWebDriver(URI.create(Cred.HUB).toURL(), options);
		driver.setFileDetector(new LocalFileDetector());
		try {
			upload(driver);
		} finally {
			driver.quit();
		}
	}

	private void upload(RemoteWebDriver driver) {
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
		driver.get(UPLOAD_PAGE);
		WebElement input = driver.findElement(By.id("file-upload"));
		input.sendKeys(sampleFile());
		driver.findElement(By.id("file-submit")).click();
		System.out.println("Uploaded: " + driver.findElement(By.id("uploaded-files")).getText());
	}

	private String sampleFile() {
		return new File("files/sample-upload-1.png").getAbsolutePath();
	}
}
