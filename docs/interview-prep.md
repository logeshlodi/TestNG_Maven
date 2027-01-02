# Interview preparation

Questions for each major topic in this repo, from beginner to advanced, with short model answers.
Say the answers out loud, then open the file named in brackets and check yourself.

- [How to explain this repo in an interview](#how-to-explain-this-repo-in-an-interview)
- [0. The worked example: a cricket scorecard](#0-the-worked-example-a-cricket-scorecard)
- [1. TestNG annotations and execution order](#1-testng-annotations-and-execution-order)
- [2. Dependencies, groups and test selection](#2-dependencies-groups-and-test-selection)
- [3. Assertions](#3-assertions)
- [4. Data-driven testing](#4-data-driven-testing)
- [5. Listeners and retries](#5-listeners-and-retries)
- [6. Parallel execution](#6-parallel-execution)
- [7. Selenium WebDriver basics and locators](#7-selenium-webdriver-basics-and-locators)
- [8. Waits and synchronisation](#8-waits-and-synchronisation)
- [9. Alerts, frames, windows, shadow DOM, JavaScript](#9-alerts-frames-windows-shadow-dom-javascript)
- [10. Files, browser options and screenshots](#10-files-browser-options-and-screenshots)
- [11. Framework design](#11-framework-design)
- [12. Selenium Grid, Docker and cloud](#12-selenium-grid-docker-and-cloud)
- [13. Maven, CI/CD and reporting](#13-maven-cicd-and-reporting)
- [14. Database testing](#14-database-testing)
- [15. Scenario questions](#15-scenario-questions)

---

## How to explain this repo in an interview

**Two-minute answer**

"This is my TestNG and Selenium learning repository. It goes from the first `@Test` to a small framework
that runs on a Selenium Grid in CI, and I modernized it in December 2026. It runs on Java 21 (CI on 21 and
25), TestNG 7.13.0, Selenium 4.55.0 with Selenium Manager, AssertJ 3.27.7, Apache POI 6.0.1 for Excel data and
H2 for the JDBC lesson, built with the Maven wrapper. The code sits under `io.github.logeshlodi.testng`:
`config` and `framework` in `src/main`, and topic packages such as `basics`, `selenium`, `challenges`,
`database` and `grid` in `src/test`. TestNG XML suites in `suites/` decide what runs: `./mvnw test` runs the
offline suite, and `-Dsuite=suites/browser.xml` runs every browser example. GitHub Actions runs the offline
suite on Ubuntu and Windows, starts every topic suite on its own, runs the browser examples in Chrome and
Firefox on local copies of the practice pages, and runs the Grid suite in Docker. It shows that I can design a
framework and also explain each TestNG feature behind it."

**Design choices and why**

- **Surefire pinned to 3.5.6** in `pom.xml`. From 3.6.0 Surefire runs TestNG through the JUnit Platform and
  no longer reads `suiteXmlFiles`, and suites are the heart of this repo. The cost is staying on an older
  plugin line.
- **`framework.DriverFactory` with a `ThreadLocal<WebDriver>`.** Each test thread gets its own browser, so
  parallel suites are safe. The trade-off: hidden state, and a forgotten `quit()` leaks browsers.
- **`config.Settings`** reads an environment variable first, then a `-D` property (`BROWSER`, `HEADLESS`,
  `GRID_URL`, `PRACTICE_SITE`). The same tests run locally, headless in CI or on a Grid.
- **Live sites by default, local copies in CI.** `support.Site` and `support.LocalSite` serve copies with the
  same ids and texts, so a demo site that is down cannot block a merge. A weekly live run still checks the
  real pages, without blocking.
- **Accounts are optional.** Cloud examples such as `grid.SauceLabsFrameTest` throw `SkipException` when
  their settings are missing, instead of failing.

**One problem I solved**

- **Situation:** the old code held a Sauce Labs key (committed since 2021), an SMTP password and a database
  login.
- **Task:** take every secret out of the code without losing the cloud, e-mail and database examples.
- **Action:** in PRs #10 and #11 I moved them to environment variables read by `config.Settings`
  (`SAUCE_USERNAME`, `SAUCE_ACCESS_KEY`, `SMTP_PASSWORD`, `DB_PASSWORD` and others), and the examples skip
  themselves without them.
- **Result:** no password or key lives in the repo now. The old values stay in git history, so the
  modernization report lists rotating them as the remaining high-priority step.

**Follow-up questions to expect**

- *How do you run one topic?* `./mvnw test -Dsuite=suites/groups.xml`, or one class with
  `-Dtest=DropdownTest`. [README, `suites/`]
- *How do you check a suite that fails on purpose?* CI runs `always-run-enabled.xml` and
  `learning-failures.xml` and checks for exactly the expected failures. [`.github/workflows/build.yml`]
- *How do you retry a flaky test?* `basics.RetryAnalyzer` implements `IRetryAnalyzer`; track retried tests,
  or flakiness hides. [`docs/framework-design.md`]
- *A click failed with `ElementClickInterceptedException`. What do you do?* Find what covers the element.
  `challenges.CreateEmployeeDataProviderTest` waits for OrangeHRM's `.oxd-form-loader` overlay to go before Save.
- *Where are screenshots of failures?* `support.ScreenshotOnFailureListener` writes them to
  `target/screenshots/`, and CI keeps them as artifacts.

**If they ask what you would improve**

- Properties files per environment, read by `Settings`.
- Checkstyle and SpotBugs in CI, and an Allure report published as a CI artifact.
- Testcontainers MySQL for the database lesson.

---

## 0. The worked example: a cricket scorecard

- **B: Walk me through one test you wrote.** "A one-day chase at 182 for 3. `@BeforeMethod` builds a fresh
  match for every test, then `firstBallIsAFour` scores a four and checks the score, the overs and the
  batter's runs and balls. The later tests depend on it, so if the first ball is scored wrongly they are
  skipped instead of failing for the same reason." (`cricket/InningsTest`)
- **B: How do you run one test method with many rows of data?** A `@DataProvider` reads
  `testdata/cricket-batters.csv` and returns one row per batter, with the expected strike rate on the same
  row. The test runs once per row, and a new batter is a new line in the file. (`cricket/StrikeRateTest`)
- **I: How does a suite run only the smoke tests?** `<groups><run><include name="smoke"/></run></groups>`
  in a `<test>` block. The `@BeforeMethod` needs `alwaysRun = true`, or the group filter leaves it out and
  the tests fail with an empty match. (`suites/cricket-worked-example.xml`)
- **I: What would you test at the edges?** 0 runs off 0 balls (no division by zero), negative runs
  (refused with `expectedExceptions`), strike rotation on an odd number of runs and at the end of an over,
  and no ball after the target is reached.

---

## 1. TestNG annotations and execution order

**Beginner**
- *What is TestNG and why use it over JUnit 4?* A test framework for Java with suites in XML, groups, dependencies, data providers, parameters, parallel runs and listeners built in. JUnit 5 has caught up on many of these; TestNG is still common in Selenium frameworks. (`AnnotationOrderTest`)
- *Order of the configuration annotations?* `@BeforeSuite` → `@BeforeTest` → `@BeforeClass` → `@BeforeMethod` → `@Test` → `@AfterMethod` → `@AfterClass` → `@AfterTest` → `@AfterSuite`. `@BeforeGroups`/`@AfterGroups` wrap the first and last test of a group.
- *What is a `<test>` in testng.xml?* A block of classes inside a suite. `@BeforeTest` runs once per `<test>` block, not per method.

**Intermediate**
- *In what order do tests without priority run?* Alphabetically by method name, not in source order. (`WithoutPriorityTest`)
- *Default priority?* 0. Lower runs first; negative values are allowed.
- *Static block, constructor, `@BeforeSuite`, `@Test`: which prints first?* Static block (class loading), constructor (TestNG creates the instance), `@BeforeSuite`, then the test. (`interview/ExecutionOrderQuizTest`)

**Advanced**
- *How does TestNG create test class instances?* One instance per class per `<test>` by default, shared by all its methods. Use `@Factory` to create several instances with different data.
- *`preserve-order` and `group-by-instances`?* `preserve-order="true"` (default) keeps classes in XML order; `group-by-instances` runs all methods of one instance before the next.

**Common mistakes:** expecting source order; putting setup in a constructor (no failure reporting); relying on priority to share state between tests.
**Best practice:** each test sets up what it needs; use `@BeforeMethod` for per-test state.
**Docs:** [TestNG documentation](https://testng.org/)

## 2. Dependencies, groups and test selection

**Beginner**
- *`dependsOnMethods`?* Runs a test only after the named tests pass; if one fails, the dependent is skipped. (`DependsOnMethodsTest`)
- *How do you run only smoke tests?* Put `groups = "Smoke"` on tests and `<include name="Smoke"/>` in the suite, or `-Dgroups=Smoke`. (`GroupsTest`, `groups.xml`)

**Intermediate**
- *`alwaysRun = true`?* On a dependent test it runs even if the dependency failed; on `@After*` methods it runs even when tests failed or were skipped. (`AlwaysRunEnabledTest`)
- *`enabled = false` vs exclude in XML?* `enabled = false` switches it off everywhere; XML exclusion is per suite.
- *Priority vs dependency?* Dependencies win: a dependent test waits for its dependency whatever its priority.

**Advanced**
- *Why are long dependency chains a smell?* One early failure skips everything after it and hides real results. Prefer independent tests with their own setup.
- *`dependsOnGroups`?* Waits for every test in a group, for example "deploy" before "smoke".

**Mistake:** a typo in `dependsOnMethods` (this repo had one); TestNG fails the run with "depends on nonexistent method".

## 3. Assertions

**Beginner**
- *Hard vs soft assertion?* A hard assertion stops the test at the first failure. A soft assertion collects failures and reports them all at `assertAll()`. (`AssertionTest`)
- *What happens if you forget `assertAll()`?* The test passes even though assertions failed.

**Intermediate**
- *Why does this repo use AssertJ?* TestNG 7.13 deprecated `org.testng.Assert` and recommends a dedicated library. AssertJ reads fluently and gives clear messages, e.g. `assertThat(list).containsExactly("a", "b")`.
- *TestNG `assertEquals(actual, expected)` vs JUnit's `(expected, actual)`?* The argument order differs, which garbles failure messages when mixed up. AssertJ avoids the problem.

**Advanced**
- *Is a `SoftAssert` thread-safe?* Create one per test method, never share it as a field across parallel tests.
- *How do you assert that code throws?* `assertThatThrownBy(() -> ...)` or `@Test(expectedExceptions = ...)`. (`ExpectedExceptionsTest`)

## 4. Data-driven testing

**Beginner**
- *`@DataProvider` vs `@Parameters`?* A data provider feeds many rows from code (or a file) into one test, running it once per row. `@Parameters` reads single values from testng.xml. (`DataProviderTest`, `ParametersTest`)
- *Return type of a data provider?* `Object[][]` or `Iterator<Object[]>`.

**Intermediate**
- *`indices`?* Runs only some rows, e.g. `{0, 2}`.
- *`parallel = true`?* Runs rows at the same time, using `data-provider-thread-count` threads (default 10). Needs thread-safe drivers.
- *`@Optional`?* A default for a parameter when the XML doesn't supply it.
- *Data provider in another class?* `dataProviderClass = X.class`; the method must be static unless TestNG can create the class.

**Advanced**
- *Reading Excel?* Apache POI (`XSSFWorkbook`), with `DataFormatter` so numbers come back as shown. (`ExcelDataProviderTest`)
- *Excel vs CSV vs JSON?* CSV and JSON diff well in git and need no library; Excel suits data maintained by non-developers. Large data sets: stream rows with an `Iterator`.

**Mistake:** real credentials in data providers or suite XML. They end up in git history. Use environment variables (`config.Settings`).

## 5. Listeners and retries

**Beginner**
- *What is a listener?* A class TestNG calls on events such as test start, pass, fail or skip. (`LoggingTestListener`)
- *How do you register one?* `<listeners>` in testng.xml, `@Listeners` on a class, or the `ServiceLoader` file.

**Intermediate**
- *How do you rerun failed tests?* `IRetryAnalyzer` on a test, an `IAnnotationTransformer` that adds it to every test, or run `testng-failed.xml` after the run. (`RerunFailedTest`)
- *How are retried attempts reported?* Earlier attempts are skipped; only the last counts as pass or fail.

**Advanced**
- *Why can't you register an `IAnnotationTransformer` with `@Listeners`?* Annotations are read before the class's own listeners load; register it in XML or via ServiceLoader.
- *Are retries good practice?* Only for known environment noise, with a low limit and tracking. Retrying hides product bugs and flaky tests.
- *Screenshot on failure?* An `ITestListener.onTestFailure` that reads the thread's driver. (`support/ScreenshotOnFailureListener`)

## 6. Parallel execution

**Beginner**
- *How do you run tests in parallel?* `parallel="methods|classes|tests|instances"` and `thread-count` on `<suite>` or `<test>`. (`parallel.xml`)

**Intermediate**
- *`invocationCount` and `threadPoolSize`?* Run one test N times, optionally on several threads. (`InvocationCountTest`, `ThreadPoolSizeTimeoutTest`)
- *`timeOut` vs `invocationTimeOut`?* `timeOut` limits one run; `invocationTimeOut` limits all invocations together.

**Advanced**
- *Why do parallel Selenium tests fail with a static WebDriver?* Threads share and overwrite one browser. Keep the driver in a `ThreadLocal` (`framework/DriverFactory`) and call `remove()` after quitting to avoid leaks in thread pools.
- *Why does `timeOut` break a ThreadLocal driver?* TestNG runs the test body on a separate thread, so the browser started there is invisible to `@AfterMethod`.
- *How many threads?* Bounded by Grid slots, CPU and memory. More threads than browsers only queue.

## 7. Selenium WebDriver basics and locators

**Beginner**
- *Locator types?* id, name, className, tagName, linkText, partialLinkText, cssSelector, xpath, plus relative locators in Selenium 4.
- *`findElement` vs `findElements`?* The first throws `NoSuchElementException`; the second returns an empty list.
- *`close()` vs `quit()`?* `close` closes the current window; `quit` ends the session and all windows.

**Intermediate**
- *CSS vs XPath?* CSS is shorter and usually faster; XPath can go up the tree and match text (`following-sibling`, `parent::`). (`WebTableTest`)
- *`//` vs `.//` inside an element?* `//` searches the whole page even from an element; `.//` searches inside it. (`DatePickerTest`)
- *`getAttribute` in Selenium 4?* Deprecated. Use `getDomAttribute` for the HTML attribute or `getDomProperty` for the live value. (`EditFieldsTest`)

**Advanced**
- *Selenium Manager?* Built into Selenium 4.6+; finds or downloads the matching driver (and browser), so WebDriverManager and `System.setProperty("webdriver.chrome.driver")` are not needed. (`FirstBrowserTest`)
- *W3C WebDriver vs BiDi?* W3C is the classic request/response protocol; WebDriver BiDi adds two-way events (console logs, network) and is replacing CDP-only features.
- *`DesiredCapabilities`?* Replaced by browser options (`ChromeOptions`) plus vendor blocks like `sauce:options`.

## 8. Waits and synchronisation

**Beginner**
- *Implicit vs explicit wait?* Implicit applies to every `findElement`; explicit waits for one condition. (`WaitTest`)
- *Why avoid `Thread.sleep`?* It always waits the full time and still fails when the app is slower.

**Intermediate**
- *Fluent wait?* An explicit wait with your own polling interval and ignored exceptions.
- *Common `ExpectedConditions`?* `visibilityOfElementLocated`, `elementToBeClickable`, `alertIsPresent`, `numberOfWindowsToBe`, `textToBe`.

**Advanced**
- *Why not mix implicit and explicit waits?* The timeouts combine unpredictably (the Selenium docs warn about it). This repo's framework uses explicit waits only.
- *`StaleElementReferenceException`?* The element was re-rendered; find it again, or wait inside a lambda that re-finds it.

## 9. Alerts, frames, windows, shadow DOM, JavaScript

- *Handle an alert?* `driver.switchTo().alert()`, then `accept`, `dismiss`, `getText`, `sendKeys`. Wait with `alertIsPresent()`. (`AlertTest`)
- *A "sweet alert"?* Plain HTML; find it like any element. `switchTo().alert()` throws `NoAlertPresentException`.
- *Screenshot with an alert open?* WebDriver throws `UnhandledAlertException`; `java.awt.Robot` captures the whole screen. (`AlertScreenshotTest`)
- *Frames?* Switch by index, name/id or element; `defaultContent()` for the top, `parentFrame()` one level up. (`FrameTest`)
- *Windows?* Save `getWindowHandle()`, loop `getWindowHandles()`, switch, `close()`, switch back. Selenium 4: `switchTo().newWindow(WindowType.TAB)`. (`WindowTest`)
- *Shadow DOM?* `element.getShadowRoot()` then CSS selectors; XPath is not supported inside a shadow root. (`ShadowDomTest`)
- *JavaScriptExecutor?* `executeScript` for reading values, scrolling, highlighting. Avoid JS clicks except as a last resort: they bypass what a real user would hit. (`JavaScriptExecutorTest`)

## 10. Files, browser options and screenshots

- *Upload a file?* `sendKeys(absolutePath)` on `<input type="file">`; several files joined by `\n`. On a Grid add `LocalFileDetector`. (`MultipleFileUploadTest`, `FileUploadTest`)
- *Download a file?* Chrome `prefs` (`download.default_directory`) or a Firefox profile; wait for the file, don't sleep. On a Grid: `setEnableDownloads(true)` then `getDownloadedFiles()` and `downloadFile()`. (`ChromeDownloadTest`, `FirefoxPdfDownloadTest`, `GridDownloadTest`)
- *Headless?* `--headless=new` (Chrome, Edge) or `-headless` (Firefox). `setHeadless()` was removed.
- *Block notifications?* `--disable-notifications` only hides the bubble; the content-setting preference really blocks it. (`DisableChromeNotificationsTest`)
- *Test a mobile layout?* Chrome `mobileEmulation`; the page needs a viewport meta tag or it lays out at 980px. (`DeviceEmulationTest`)

## 11. Framework design

**Intermediate**
- *Page Object Model?* One class per page with locators and business actions; tests read like steps and locator changes live in one place. (`framework/pages`, `PageObjectTest`)
- *Fluent page objects?* Methods return a page, so calls chain: `login.open(url).signInAs(u, p)`.
- *Page Factory (`@FindBy`)?* Still works but is discouraged by the Selenium team (stale proxies, hidden waits). Plain `By` fields are clearer.

**Advanced**
- *Patterns in this framework?* Factory (`DriverFactory`), Strategy (`BrowserType`), Template Method (`BaseTest` hooks), Observer (listeners), Singleton-style lazy server (`LocalSite`), configuration over code (`Settings`).
- *Where should secrets live?* Environment variables or a secret manager, injected by CI. Never in code, XML or properties in git. (`config/Settings`)
- *Wrapper/keyword frameworks vs page objects?* Wrappers centralise logging and screenshots per action but lead to long procedural tests; page objects model the app. Many frameworks combine both. (`driver/GenericWrapper`)
- *What made the old wrapper fragile?* A static shared driver (breaks parallel runs) and catch-and-print blocks (failed steps passed).

## 12. Selenium Grid, Docker and cloud

- *What is Selenium Grid 4?* A router, distributor, session map and nodes; the hub mode bundles them. Tests use `RemoteWebDriver` with the Grid URL. (`grid/GridLinkCountTest`)
- *How do you start one locally?* `docker compose up -d` with `docker-compose.yml` (hub plus Chrome and Firefox nodes).
- *Which node ran my session?* Grid 4's GraphQL endpoint: `{ session(id: "...") { nodeUri } }`. The Grid 3 `/grid/api/testsession` endpoint is gone. (`challenges/GridNodeLookupTest`)
- *Why `--shm-size=2g`?* Chrome crashes with Docker's default 64 MB shared memory.
- *Cloud providers?* Sauce Labs, BrowserStack, LambdaTest: same RemoteWebDriver, a vendor capability block, credentials from secrets. (`grid/SauceLabsFrameTest`)
- *Grid vs cloud trade-off?* Grid is free and fast on your network but you maintain it; cloud gives many browser/OS/device combinations, videos and logs, at a cost and with network latency.

## 13. Maven, CI/CD and reporting

- *Why pin Surefire to 3.5.x here?* Surefire 3.6+ runs TestNG through the JUnit Platform and no longer reads TestNG XML suites (`suiteXmlFiles`).
- *Run one suite, one class, one group?* `-Dsuite=...` (this pom), `-Dtest=ClassName`, `-Dgroups=Smoke`.
- *Maven wrapper?* `mvnw` pins the Maven version so every machine and CI builds the same way.
- *Version ranges like `[2.7,)`?* Avoid: builds change without a code change.
- *Where are reports?* `target/surefire-reports/index.html` and `emailable-report.html`; CI uploads them as artifacts.
- *What does CI run here?* Offline suite on Ubuntu and Windows with Java 21 and 25, browser suite in headless Chrome and Firefox, and the Grid suite in Docker. Live sites and cloud run weekly. (`.github/workflows`)

## 14. Database testing

- *Why check the database after a UI action?* To prove the data was stored correctly, not just shown. (`database/CreateEmployeeDatabaseTest`)
- *`Statement` vs `PreparedStatement`?* `PreparedStatement` binds values, preventing SQL injection and allowing query plan reuse. (`InMemoryDatabaseTest`)
- *Database tests without a shared server?* In-memory H2 for logic; Testcontainers for a real MySQL in Docker.
- *Closing connections?* try-with-resources.

## 15. Scenario questions

- *Tests pass locally and fail in CI.* Check headless differences (window size, fonts), timing (use explicit waits), missing secrets, the browser version, and screenshots from the CI artifact.
- *A test fails one time in ten.* Look for missing waits, shared state between tests, data collisions in parallel runs, and animations. Fix the cause; a retry is a last resort and should be tracked.
- *The demo site you test against went down.* Own your test environment: serve fixtures locally (`support/LocalSite`), mock external services, keep live-site checks in a separate, non-blocking job.
- *Suite takes 2 hours.* Parallelise with ThreadLocal drivers and a Grid, move checks down to API or unit level, run smoke on every PR and the full suite nightly.
- *A secret was committed.* Rotate it first; removing it from code doesn't remove it from history. Then move it to CI secrets and consider rewriting history.

### Frequently asked one-liners

- `@BeforeTest` runs once per `<test>` block, `@BeforeClass` once per class, `@BeforeMethod` before every test method.
- A skipped test is not a failed test: dependencies, `SkipException` and retries produce skips.
- `driver.navigate().to(url)` and `driver.get(url)` both wait for the page load; `navigate()` also gives back, forward and refresh.

### Official documentation

- [TestNG](https://testng.org/)
- [Selenium documentation](https://www.selenium.dev/documentation/)
- [Maven Surefire with TestNG](https://maven.apache.org/surefire/maven-surefire-plugin/examples/testng.html)
- [AssertJ](https://assertj.github.io/doc/)
- [Docker Selenium](https://github.com/SeleniumHQ/docker-selenium)
- [Apache POI](https://poi.apache.org/)
