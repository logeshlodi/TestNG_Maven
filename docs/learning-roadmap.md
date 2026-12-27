# Learning roadmap

Work through the steps in order. Each step names the files to read and the command that runs them.
All commands run from the repository root. On Windows use `mvnw.cmd` instead of `./mvnw`.

Every step ends with interview questions in [INTERVIEW-PREP.md](INTERVIEW-PREP.md).

Some topics have a second way to do the same thing, from earlier laptop examples: see
[LAPTOP-EXAMPLES.md](LAPTOP-EXAMPLES.md).

| # | Topic | Read | Run |
|---|-------|------|-----|
| 1 | Installation | [Setup](SETUP-AND-TROUBLESHOOTING.md) | `java -version`, `./mvnw -v` |
| 2 | Project setup | `pom.xml`, `.mvn/wrapper`, `.gitignore` | `./mvnw test` |
| 3 | TestNG basics: `@Test`, annotation order | `TestNGBasics/TestNG_AnnotationOrderExamples` | `-Dsuite="TestNG XML Folder/TestNG_AnnotationOrder.xml"` |
| 4 | Execution order: priority, no priority | `TestNG_PriorityExamples`, `TestNG_withoutPriorityExamples` | `TestNG_Priority.xml`, `TestNG_withoutPriority.xml` |
| 5 | Dependencies, `alwaysRun`, `enabled` | `TestNG_DependOnMethodExamples`, `TestNG_alwaysRunEnabledExamples` | `TestNG_DependOnMethod.xml`, `learning-failures.xml` |
| 6 | Groups | `TestNG_GroupsExamples` | `TestNG_Groups.xml` |
| 7 | Assertions: hard, soft, AssertJ | `TestNG_AssertionExamples` | `TestNG_Assertion.xml` |
| 8 | Expected exceptions | `TestNG_ExpectedExceptionsExamples` | `TestNG_ExpectedExceptions.xml` |
| 9 | Interview puzzle: static block, constructor, `@BeforeSuite` | `interviewQuestions/Guess` | `offline.xml` |
| 10 | Listeners | `TestNG_ITestListenersExamples`, `support/ScreenshotOnFailureListener` | `TestNG_threadPoolSize_Listeners.xml` |
| 11 | Retries: `IRetryAnalyzer`, `IAnnotationTransformer` | `TestNG_RetryAnalyzerExamples`, `TestNG_AnnotationTransformerExamples`, `TestNG_RerunFailedTestCasesExamples` | `TestNG_RerunFailedTestCases.xml` |
| 12 | First browser test, Selenium Manager | `TestNG_Maven/SimpleTest` | `-Dtest=SimpleTest` |
| 13 | Locators and edit fields | `TestNG_SeleniumExamples/EditFieldsExamples` | `-Dtest=EditFieldsExamples` |
| 14 | Buttons, element position, CSS values | `ButtonExamples` | `-Dtest=ButtonExamples` |
| 15 | Dropdowns (`Select`) | `DropDownExamples` | `-Dtest=DropDownExamples` |
| 16 | Waits: implicit, explicit, fluent | `WaitExamples` | `-Dtest=WaitExamples` |
| 17 | Alerts | `AlertExamples`, `challenge/AlertSnap` | `-Dtest=AlertExamples`, `desktop.xml` (needs a screen) |
| 18 | Frames | `FrameExamples`, `challenge/ZoomPage` | `-Dtest=FrameExamples` |
| 19 | Windows and tabs | `WindowExamples` | `-Dtest=WindowExamples` |
| 20 | JavaScriptExecutor | `JavaScriptExecutorExamples` | `-Dtest=JavaScriptExecutorExamples` |
| 21 | Shadow DOM | `ShadowDomExamples` | `-Dtest=ShadowDomExamples` |
| 22 | Web tables, calendars | `WebTableExamples`, `challenge/DatePicker_KendoCalendar` | `-Dtest=WebTableExamples` |
| 23 | Browser options: notifications, device emulation | `challenge/DisableChromeNotification`, `TestNG_Maven/SetDeviceMode` | `-Dtest=SetDeviceMode` |
| 24 | File upload | `challenge/UploadFileUsingFileDetector`, `TestNG_Maven/UploadFiles` | `-Dtest=UploadFileUsingFileDetector` |
| 25 | File download (Chrome prefs, Firefox profile) | `challenge/DownloadFiles`, `challenge/DownloadPDF` | `-Dtest=DownloadFiles`, `firefox.xml` |
| 26 | Parameters from XML | `TestNG_ParametersExamples` | `TestNG_Parameters.xml` |
| 27 | Data-driven: `@DataProvider`, Excel | `TestNG_dataProviderExamples`, `TestNG_ExcelDataProviderExamples` | `TestNG_dataProvider.xml` |
| 28 | Database checks with JDBC | `dataBaseTesting/DataBaseConnectionTest`, `DataBaseConnection`, `CreateLead` | `-Dtest=DataBaseConnectionTest` |
| 29 | Keyword wrapper | `src/main/java/myDriver`, `src/test/java/myDriver/WrapperExamples` | `-Dtest=WrapperExamples` |
| 30 | Page Object Model, fluent pages | `src/main/java/framework/pages`, `PageObjectExamples` | `-Dtest=PageObjectExamples` |
| 31 | Driver factory, ThreadLocal, configuration | `framework/DriverFactory`, `framework/BrowserType`, `config/Settings`, `support/BaseTest` | `BROWSER=firefox ./mvnw test -Dtest=PageObjectExamples` |
| 32 | Parallel execution | `TestNG_invocationCountExamples`, `TestNG_threadPoolSize_TimeoutExamples` (`dropDown` on 2 threads, the laptop variant `dropDownOnFourThreads` on 4), `parallel.xml` vs `sequential.xml` | `parallel.xml` |
| 33 | Reporting | `target/surefire-reports/index.html`, `emailable-report.html`, `challenge/SendEmailReport`, `SendEmailReportTest` (offline) | any suite |
| 34 | Docker and Selenium Grid | `docker-compose.yml`, `gridScript/CrystalCruises`, `challenge/SampleTest` (JDK HttpClient), `challenge/SampleTestHttpClient5` + `challenge/ActiveNodeDeterminer` (Apache HttpClient 5, second way), `challenge/DownloadFiles2` | `docker compose up -d`, then `GRID_URL=http://localhost:4444 ./mvnw test -Dsuite="TestNG XML Folder/grid.xml"` |
| 35 | Cloud runs | `gridScript/JqueryUi` (Sauce Labs), `TestNG_Maven/UploadFiles` (BrowserStack) | `cloud.xml` with your own account |
| 36 | CI/CD | `.github/workflows/build.yml`, `live-sites.yml`, `.github/dependabot.yml` | push a branch |
| 37 | Real-world scenarios and best practices | [INTERVIEW-PREP.md](INTERVIEW-PREP.md), [FRAMEWORK-DESIGN.md](FRAMEWORK-DESIGN.md) | |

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
