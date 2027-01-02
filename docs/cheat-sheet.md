# TestNG cheat sheet

One page of the commands and code this repository uses. On Windows use `mvnw.cmd` instead of `./mvnw`.
New words are in the [glossary](learning/glossary.md).

## Commands

```bash
./mvnw test                                              # suites/offline.xml: every TestNG basic, no browser
./mvnw verify                                            # the same, as CI runs it
./mvnw test -Dsuite=suites/cricket-worked-example.xml    # the cricket worked example
./mvnw test -Dsuite=suites/groups.xml                    # one topic suite (any file in suites/)
./mvnw test -Dtest=WaitTest                              # one class
./mvnw test -Dtest=WaitTest#fluentWait                   # one method
./mvnw test -Dsuite=suites/browser.xml                   # every browser example, on the live sites
./mvnw test -Dsuite=suites/browser.xml -DPRACTICE_SITE=local   # the same on the local copies
./mvnw test -Dtest=FirstBrowserTest -DHEADLESS=false     # watch the browser
BROWSER=firefox ./mvnw test -Dtest=PageObjectTest        # or edge
./mvnw test -Dsuite=suites/parallel.xml                  # four classes in parallel
./mvnw test -Dsuite=suites/learning-failures.xml         # tests that fail on purpose, to read reports
./mvnw test -Dsuite=suites/allure.xml && allure serve target/allure-results   # Allure report
docker compose up -d && GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml   # on a Grid
```

## Annotations, in the order they run

```java
@BeforeSuite  @BeforeTest  @BeforeClass  @BeforeMethod
@Test
@AfterMethod  @AfterClass  @AfterTest  @AfterSuite
@BeforeMethod(alwaysRun = true) public void newMatch() { innings = Innings.chennaiAfter32Overs(); }
```

## `@Test` attributes

```java
@Test(priority = 1)                                      // lower runs first
@Test(groups = { "smoke", "regression" })                // case-sensitive names
@Test(dependsOnMethods = "startOfOver33")                // skipped if that one fails
@Test(dependsOnGroups = "smoke")
@Test(enabled = false)                                   // switched off
@Test(description = "32.1: Pillai to Iyer, FOUR")        // shown in the report
@Test(expectedExceptions = IllegalArgumentException.class,
      expectedExceptionsMessageRegExp = "Runs off one ball must be 0 to 6.*")
@Test(timeOut = 2000)                                    // fails after 2 seconds
@Test(invocationCount = 3, threadPoolSize = 2)           // 3 times, 2 at once
@Test(retryAnalyzer = RetryAnalyzer.class)               // retried when it fails
```

## Data

```java
@DataProvider(name = "batters")
public Object[][] batters() { return new Object[][] { { "Rohan Iyer", 64, 58, "110.3" } }; }

@Test(dataProvider = "batters")
public void matchesTheScorecard(String batter, int runs, int balls, String expected) { ... }

@Test(dataProvider = "cardNumbers", dataProviderClass = TestDataProviders.class)   // shared providers
@DataProvider(name = "login", parallel = true, indices = { 0, 2 })                 // some rows, in parallel
@Parameters({ "browser" }) @Test public void run(@Optional("chrome") String browser) { ... }
@Factory(dataProvider = "screens") public FactoryTest(String screen, int widthInPixels) { ... }
```

## Asserts

```java
assertThat(innings.score()).isEqualTo("CHE 186/3");                // AssertJ, hard
assertThat(StrikeRate.of(64, 58)).hasToString("110.3");
assertThat(innings.striker().name()).as("on strike").isEqualTo("Kabir Nair");
SoftAssertions.assertSoftly(soft -> { soft.assertThat(a).isTrue(); soft.assertThat(b).isFalse(); });
SoftAssert softAssert = new SoftAssert(); softAssert.assertEquals(actual, expected); softAssert.assertAll();
Assert.assertEquals(actual, expected);                             // TestNG's own, hard
```

## Suite file

```xml
<suite name="Cricket worked example" parallel="classes" thread-count="2">
  <listeners><listener class-name="io.github.logeshlodi.testng.basics.LoggingTestListener"/></listeners>
  <parameter name="browser" value="chrome"/>
  <test name="Smoke">
    <groups><run><include name="smoke"/><exclude name="slow"/></run></groups>
    <classes><class name="io.github.logeshlodi.testng.cricket.InningsTest"/></classes>
  </test>
  <suite-files><suite-file path="test-design.xml"/></suite-files>
</suite>
```

## Selenium in this repository

```java
public class MyTest extends BaseTest {                             // fresh browser per test, always closed
    @Test public void title() {
        driver.get(page("https://the-internet.herokuapp.com/", "theinternet/index.html"));   // live or local copy
        assertThat(driver.getTitle()).isEqualTo("The Internet");
    }
}
new WebDriverWait(driver, Duration.ofSeconds(15)).until(ExpectedConditions.visibilityOfElementLocated(By.id("finish")));
new Select(driver.findElement(By.name("select-default"))).selectByVisibleText("Four");
driver.switchTo().frame(frameElement); driver.switchTo().defaultContent(); driver.switchTo().alert().accept();
// Never: Thread.sleep(2000);
```

## Where things are

| Looking for | Path |
| --- | --- |
| Suite files | `suites/` |
| TestNG basics | `src/test/java/io/github/logeshlodi/testng/basics/` |
| The cricket worked example | `src/test/java/io/github/logeshlodi/testng/cricket/` |
| Test data (CSV, Excel) | `src/test/resources/testdata/` |
| Local copies of the practice pages | `src/test/resources/site/` |
| Driver factory, settings, page objects | `src/main/java/io/github/logeshlodi/testng/` |
| Reports | `target/surefire-reports/index.html`, `emailable-report.html` |
| Screenshots of failed tests | `target/screenshots/` |
| Allure results | `target/allure-results/` |
