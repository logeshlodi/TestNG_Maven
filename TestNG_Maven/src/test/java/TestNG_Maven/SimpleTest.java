package TestNG_Maven;

import org.openqa.selenium.WebDriver;
import org.testng.annotations.Test;
//import org.testng.annotations.BeforeMethod;
//import org.testng.annotations.AfterMethod;
import org.openqa.selenium.chrome.ChromeDriver;
import org.testng.Assert;
import org.testng.annotations.*;
 
public class SimpleTest {
 WebDriver driver ;
 @Test
 public void f() {
   
     String baseUrl = "https://www.toolsqa.com/";
       
          
         System.out.println("Launching Google Chrome browser"); 
         System.setProperty("webdriver.chrome.driver","E:\\Selenium Automation\\Dependency Jar Files\\Selenium Driver Packages\\Chrome\\chromedriver.exe");
         driver = new ChromeDriver();
         driver.get(baseUrl);
         String testTitle = "Free QA Automation Tools For Everyone";
         String originalTitle = driver.getTitle();
         Assert.assertEquals(originalTitle, testTitle);
  }
 
 @BeforeMethod
 public void beforeMethod() {
 System.out.println("Starting Test On Chrome Browser");
 }
 
 @AfterMethod
 public void afterMethod() {
 driver.close();
 System.out.println("Finished Test On Chrome Browser");
 }
}