package TestNG_Maven;

import static org.assertj.core.api.Assertions.assertThat;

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

import framework.DriverFactory;
import support.LocalSite;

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

	// BrowserStack browsers can't reach the practice site on your machine without a tunnel,
	// so the cloud run uses a public upload page.
	private static final String PUBLIC_UPLOAD_PAGE = "https://the-internet.herokuapp.com/upload";

	@Test
	public void uploadWithHeadlessChrome() {
		if (DriverFactory.remote()) {
			throw new SkipException("Shows a local browser; the Grid run is covered by UploadFileUsingFileDetector");
		}
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new");
		RemoteWebDriver driver = new ChromeDriver(options);
		try {
			uploadToPracticeSite(driver);
		} finally {
			driver.quit();
		}
	}

	@Test(enabled = false, description = "Same flow in Firefox; enable it when Firefox is installed")
	public void uploadWithFirefox() {
		RemoteWebDriver driver = new FirefoxDriver();
		try {
			uploadToPracticeSite(driver);
		} finally {
			driver.quit();
		}
	}

	@Test(groups = "cloud")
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
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
			driver.get(PUBLIC_UPLOAD_PAGE);
			driver.findElement(By.id("file-upload")).sendKeys(sampleFile());
			driver.findElement(By.id("file-submit")).click();
			assertThat(driver.findElement(By.id("uploaded-files")).getText()).isEqualTo("sample-upload-1.png");
		} finally {
			driver.quit();
		}
	}

	private void uploadToPracticeSite(RemoteWebDriver driver) {
		driver.get(LocalSite.page("upload.html"));
		WebElement input = driver.findElement(By.id("file-upload"));
		input.sendKeys(sampleFile());
		assertThat(driver.findElement(By.cssSelector("#uploaded-files li")).getText()).isEqualTo("sample-upload-1.png");
	}

	private String sampleFile() {
		return new File("files/sample-upload-1.png").getAbsolutePath();
	}
}
