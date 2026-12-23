package TestNG_Maven;


import java.net.URI;
import java.net.URL;

//import org.testng.annotations.BeforeMethod;
//import org.testng.annotations.AfterMethod;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
import org.openqa.selenium.remote.DesiredCapabilities;
import org.openqa.selenium.remote.RemoteWebDriver;
import java.util.HashMap;

public class SetDeviceMode {
    private RemoteWebDriver driver;
    private SetDeviceMode api;
    private String score;

    @BeforeMethod
    public void setUp() throws Exception {
        String username = System.getenv("CBTUSRNAME").replaceAll("@", "%40");
        String authkey = System.getenv("CBTAUTH");
        System.out.println(username);

        DesiredCapabilities caps = new DesiredCapabilities();
        HashMap<String, String> cbtoptions = new HashMap<String, String>();

        cbtoptions.put("record_video", "true");
        cbtoptions.put("screenResolution", "1366x768");
        caps.setCapability("name", "CBT Java");
        caps.setCapability("browserName", "Chrome");
        caps.setCapability("browserVersion", "84");
        caps.setCapability("platformName", "Windows 10");
        caps.setCapability("cbt:options", cbtoptions);


        //api = new SetDeviceMode(username, authkey);
        api = new SetDeviceMode();

        String hubAddress = String.format("http://%s:%s@hub.crossbrowsertesting.com:80/wd/hub", username, authkey);
        URL url = URI.create(hubAddress).toURL();
        driver = new RemoteWebDriver(url, caps);
        // record a video using the API instead of the capabilities above.
        //api.record_video(driver.getSessionId().toString());
    }

    @Test
    public void testToDo() {
        // test 1: Get title.
        driver.get("https://www.whatsmybrowser.org");
        // test 2:check what title equals.
        Assert.assertEquals("What browser am I using?", driver.getTitle());
        System.out.println(driver.getTitle());
        score = "Pass";
    }

    @AfterMethod
    public void tearDown() throws Exception {
        if (driver != null) {
            // Set the score depending on the tests.
            //api.setScore(score, driver.getSessionId().toString());
            driver.quit();
            System.out.println(score);
        }
    }
}