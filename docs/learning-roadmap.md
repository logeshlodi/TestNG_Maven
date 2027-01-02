# Learning roadmap

New to testing? Start with the [beginner kit](learning/start-here.md): plain-English chapters, a
[cricket worked example](learning/worked-example-cricket.md) and a [learning order](learning/README.md)
that groups these steps into four chapters.

Work through the steps in order. Each step names the files to read and the command that runs them.
All commands run from the repository root. On Windows use `mvnw.cmd` instead of `./mvnw`.
Class paths such as `basics/PriorityTest` are relative to `src/test/java/io/github/logeshlodi/testng`
(or `src/main/java/...` for the framework), and suites live in `suites/`.

Every step ends with interview questions in [interview-prep.md](interview-prep.md).

Some topics have a second way to do the same thing, from earlier laptop examples: see
[laptop-files.md](laptop-files.md).

| # | Topic | Read | Run |
|---|-------|------|-----|
| 0 | Worked example: a cricket scorecard | [Worked example](learning/worked-example-cricket.md), `cricket/StrikeRateTest`, `cricket/InningsTest` | `-Dsuite=suites/cricket-worked-example.xml` |
| 1 | Installation | [Setup](setup-and-troubleshooting.md) | `java -version`, `./mvnw -v` |
| 2 | Project setup | `pom.xml`, `.mvn/wrapper`, `.gitignore` | `./mvnw test` |
| 3 | TestNG basics: `@Test`, annotation order | `basics/AnnotationOrderTest` | `-Dsuite=suites/annotation-order.xml` |
| 4 | Execution order: priority, no priority | `PriorityTest`, `WithoutPriorityTest` | `priority.xml`, `without-priority.xml` |
| 5 | Dependencies, `alwaysRun`, `enabled` | `DependsOnMethodsTest`, `AlwaysRunEnabledTest` | `depends-on-methods.xml`, `learning-failures.xml` |
| 6 | Groups | `GroupsTest` | `groups.xml` |
| 7 | Assertions: hard, soft, AssertJ | `AssertionTest` | `assertion.xml` |
| 8 | Expected exceptions | `ExpectedExceptionsTest` | `expected-exceptions.xml` |
| 9 | Interview puzzle: static block, constructor, `@BeforeSuite` | `interview/ExecutionOrderQuizTest` | `offline.xml` |
| 10 | Listeners | `LoggingTestListener`, `support/ScreenshotOnFailureListener` | `thread-pool-size-listeners.xml` |
| 11 | Retries: `IRetryAnalyzer`, `IAnnotationTransformer` | `RetryAnalyzer`, `RetryAnnotationTransformer`, `RerunFailedTest` | `rerun-failed-tests.xml` |
| 12 | First browser test, Selenium Manager | `browser/FirstBrowserTest` | `-Dtest=FirstBrowserTest` |
| 13 | Locators and edit fields | `selenium/EditFieldsTest` | `-Dtest=EditFieldsTest` |
| 14 | Buttons, element position, CSS values | `ButtonTest` | `-Dtest=ButtonTest` |
| 15 | Dropdowns (`Select`) | `DropdownTest` | `-Dtest=DropdownTest` |
| 16 | Waits: implicit, explicit, fluent | `WaitTest` | `-Dtest=WaitTest` |
| 17 | Alerts | `AlertTest`, `challenges/AlertScreenshotTest` | `-Dtest=AlertTest`, `desktop.xml` (needs a screen) |
| 18 | Frames | `FrameTest`, `challenges/ZoomPageTest` | `-Dtest=FrameTest` |
| 19 | Windows and tabs | `WindowTest` | `-Dtest=WindowTest` |
| 20 | JavaScriptExecutor | `JavaScriptExecutorTest` | `-Dtest=JavaScriptExecutorTest` |
| 21 | Shadow DOM | `ShadowDomTest` | `-Dtest=ShadowDomTest` |
| 22 | Web tables, calendars | `WebTableTest`, `challenges/DatePickerTest` | `-Dtest=WebTableTest` |
| 23 | Browser options: notifications, device emulation | `challenges/DisableChromeNotificationsTest`, `browser/DeviceEmulationTest` | `-Dtest=DeviceEmulationTest` |
| 24 | File upload | `challenges/MultipleFileUploadTest`, `browser/FileUploadTest` | `-Dtest=MultipleFileUploadTest` |
| 25 | File download (Chrome prefs, Firefox profile) | `challenges/ChromeDownloadTest`, `challenges/FirefoxPdfDownloadTest` | `-Dtest=ChromeDownloadTest`, `firefox.xml` |
| 26 | Parameters from XML | `ParametersTest` | `parameters.xml` |
| 27 | Data-driven: `@DataProvider`, Excel | `DataProviderTest`, `ExcelDataProviderTest` | `data-provider.xml` |
| 28 | Database checks with JDBC | `database/InMemoryDatabaseTest`, `DatabaseUtils`, `CreateEmployeeDatabaseTest` | `-Dtest=InMemoryDatabaseTest` |
| 29 | Keyword wrapper | `driver/GenericWrapper` (main), `driver/WrapperTest` | `-Dtest=WrapperTest` |
| 30 | Page Object Model, fluent pages | `framework/pages` (main), `PageObjectTest` | `-Dtest=PageObjectTest` |
| 31 | Driver factory, ThreadLocal, configuration | `framework/DriverFactory`, `framework/BrowserType`, `config/Settings`, `support/BaseTest` | `BROWSER=firefox ./mvnw test -Dtest=PageObjectTest` |
| 32 | Parallel execution | `InvocationCountTest`, `ThreadPoolSizeTimeoutTest` (`dropDown` on 2 threads, the laptop variant `dropDownOnFourThreads` on 4), `parallel.xml` vs `sequential.xml` | `parallel.xml` |
| 33 | Reporting | `target/surefire-reports/index.html`, `emailable-report.html`, `challenges/SendEmailReportExample`, `SendEmailReportTest` (offline) | any suite |
| 34 | Docker and Selenium Grid | `docker-compose.yml`, `grid/GridLinkCountTest`, `challenges/GridNodeLookupTest` (JDK HttpClient), `challenges/GridNodeLookupHttpClient5Test` + `challenges/ActiveNodeDeterminer` (Apache HttpClient 5, second way), `challenges/GridDownloadTest` | `docker compose up -d`, then `GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml` |
| 35 | Cloud runs | `grid/SauceLabsFrameTest` (Sauce Labs), `browser/FileUploadTest` (BrowserStack) | `cloud.xml` with your own account |
| 36 | CI/CD | `.github/workflows/build.yml`, `live-sites.yml`, `.github/dependabot.yml` | push a branch |
| 37 | Real-world scenarios and best practices | [interview-prep.md](interview-prep.md), [framework-design.md](framework-design.md) | |
| 38 | Allure reports: steps, attachments, labels, categories | [allure-reports.md](allure-reports.md), `reporting/AllureReportTest`, `reporting/AllureBrowserTest` | `allure.xml`, then `allure serve target/allure-results` |

## Suggested pace

- **Week 1:** steps 1 to 11. Everything runs offline in a few seconds.
- **Week 2:** steps 12 to 25. One Selenium topic a day; change its local copy in `src/test/resources/site` and run with `-DPRACTICE_SITE=local` to watch the test fail.
- **Week 3:** steps 26 to 33. Data, wrappers, page objects, parallel runs.
- **Week 4:** steps 34 to 37. Grid, cloud, CI, then the interview questions out loud.

## How to practise

1. Run the example and read the report.
2. Break it: change a locator or an expected value, run again, read the failure message.
3. Rewrite it from memory in a new class.
4. Answer the matching interview questions without looking.
