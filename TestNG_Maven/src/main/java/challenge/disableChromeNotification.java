package challenge;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

public class disableChromeNotification {

	public static void main(String[] args) {
		//System.setProperty("webdriver.chrome.driver","./driver/chromedriver.exe");
		ChromeOptions op = new ChromeOptions();
		op.addArguments("--disable-notifications");
		// Options must be set BEFORE the driver starts; the old code changed them afterwards,
		// so they had no effect. setHeadless(true) was removed in Selenium 4: use the argument.
		op.addArguments("--headless=new");
		ChromeDriver driver = new ChromeDriver(op);

		driver.get("https://www.google.co.in/");
		System.out.println(driver.getTitle());
		driver.quit();
	}

}
