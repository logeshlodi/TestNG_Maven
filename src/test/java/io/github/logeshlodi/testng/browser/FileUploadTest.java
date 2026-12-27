package io.github.logeshlodi.testng.browser;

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
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.remote.LocalFileDetector;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.testng.SkipException;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.framework.BrowserType;
import io.github.logeshlodi.testng.framework.DriverFactory;
import io.github.logeshlodi.testng.support.Site;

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
 *
 * <p>Dec 2026: the local runs now choose the file on the-internet.herokuapp.com/upload, the same
 * public page the BrowserStack run uses, instead of a page that only existed in the local practice
 * site. They check the file the input holds and do not press Upload, so nothing is sent to the
 * site. The Firefox way was switched off ({@code enabled = false}); it now starts headless on CI
 * like the others and runs in {@code firefox.xml}.
 */
public class FileUploadTest {

	// BrowserStack browsers can't reach the local practice site on your machine without a tunnel,
	// so the cloud run always uses the public upload page.
	private static final String PUBLIC_UPLOAD_PAGE = "https://the-internet.herokuapp.com/upload";

	@Test
	public void uploadWithHeadlessChrome() {
		if (DriverFactory.remote()) {
			throw new SkipException("Shows a local browser; the Grid run is covered by MultipleFileUploadTest");
		}
		ChromeOptions options = new ChromeOptions();
		options.addArguments("--headless=new");
		RemoteWebDriver driver = new ChromeDriver(options);
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
		try {
			uploadToPracticeSite(driver);
		} finally {
			driver.quit();
		}
	}

	@Test(description = "Same flow in Firefox (needs Firefox installed)")
	public void uploadWithFirefox() {
		if (DriverFactory.remote()) {
			throw new SkipException("Shows a local browser; the Grid run is covered by MultipleFileUploadTest");
		}
		FirefoxOptions options = BrowserType.firefoxOptions(DriverFactory.headless());
		RemoteWebDriver driver = new FirefoxDriver(options);
		driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
		try {
			uploadToPracticeSite(driver);
		} finally {
			driver.quit();
		}
	}

	@Test(groups = "cloud")
	public void uploadOnBrowserStack() throws Exception {
		if (!BrowserStackConfig.available()) {
			throw new SkipException("Set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY to run on BrowserStack");
		}
		ChromeOptions options = new ChromeOptions();
		Map<String, Object> browserStackOptions = new HashMap<>();
		browserStackOptions.put("os", "Windows");
		browserStackOptions.put("osVersion", "11");
		browserStackOptions.put("userName", BrowserStackConfig.username());
		browserStackOptions.put("accessKey", BrowserStackConfig.accessKey());
		browserStackOptions.put("sessionName", "TestNG_Maven file upload");
		options.setCapability("bstack:options", browserStackOptions);

		RemoteWebDriver driver = new RemoteWebDriver(URI.create(BrowserStackConfig.HUB).toURL(), options);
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
		driver.get(Site.page(PUBLIC_UPLOAD_PAGE, "theinternet/upload.html"));
		WebElement fileInput = driver.findElement(By.id("file-upload"));
		fileInput.sendKeys(sampleFile());
		// Browsers show a chosen file as "C:\fakepath\<name>" so pages never see your folders.
		assertThat(fileInput.getDomProperty("value")).endsWith("sample-upload-1.png");
	}

	private String sampleFile() {
		return new File("files/sample-upload-1.png").getAbsolutePath();
	}
}
