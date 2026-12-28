# Migration notes: the December 2026 naming pass

Folders, classes, suites and docs were renamed so every learning repo follows one naming
convention: lowercase packages under one base package, class names that end in their role, and
kebab-case file names. Behaviour did not change: the same tests run in every suite, against the same
pages, with the same locators and assertions. If you have an old clone, notes or bookmarks, use the
tables below to find the new name. `git log --follow <new path>` still shows a file's whole history.

## Conventions

- **Base package:** `io.github.logeshlodi.testng`, so the code lives in
  `src/main/java/io/github/logeshlodi/testng/` and `src/test/java/io/github/logeshlodi/testng/`.
  The docs shorten names to the part after the base package (`selenium.WaitTest`).
- **Packages:** short lowercase topic names (`basics`, `selenium`, `challenges`, ...).
- **Classes:** PascalCase without underscores, ending in their role: `...Test` (a test class),
  `...Page` (a page object), `...Example` (a runnable `main()` program), `...Listener`, `...Config`,
  `...Utils`. TestNG picks classes from the suite XML files, not from their names, so the
  suffix changes nothing about what runs.
- **Methods and variables:** camelCase names that say what they hold (`loginPage`, `expectedFile`,
  `originalWindow`); loop counters stay `i`/`j`/`k`; constants are `UPPER_SNAKE_CASE`.
- **Suites:** in `suites/` (was `TestNG XML Folder/`, which had spaces), kebab-case and named for what
  they run (`suites/priority.xml`).
- **Docs:** lowercase kebab-case (`docs/learning-roadmap.md`). `README.md`, `CHANGELOG.md`,
  `CONTRIBUTING.md` and `SECURITY.md` keep their names.
- **Maven:** `artifactId` is `learn-testng`, the repository's planned new name. The repository itself
  is still `TestNG_Maven` on GitHub, so clone URLs and badges keep that name until it is renamed.

## Packages

| Old package | New package |
|-------------|-------------|
| `config` | `io.github.logeshlodi.testng.config` |
| `framework` | `io.github.logeshlodi.testng.framework` |
| `framework.pages` | `io.github.logeshlodi.testng.framework.pages` |
| `myDriver` | `io.github.logeshlodi.testng.driver` |
| `support` | `io.github.logeshlodi.testng.support` |
| `TestNGBasics` | `io.github.logeshlodi.testng.basics` |
| `TestNG_SeleniumExamples` | `io.github.logeshlodi.testng.selenium` |
| `TestNG_Maven` | `io.github.logeshlodi.testng.browser` |
| `challenge` | `io.github.logeshlodi.testng.challenges` |
| `dataBaseTesting` | `io.github.logeshlodi.testng.database` |
| `gridScript` | `io.github.logeshlodi.testng.grid` |
| `interviewQuestions` | `io.github.logeshlodi.testng.interview` |

## Classes

Classes not listed (for example `BaseTest`, `DriverFactory`, `LoginPage`, `ActiveNodeDeterminer`,
`SendEmailReportTest`) kept their names and only moved to the new package.

| Old class | New class |
|-----------|-----------|
| `TestNGBasics.TestNG_AnnotationOrderExamples` | `basics.AnnotationOrderTest` |
| `TestNGBasics.TestNG_AnnotationTransformerExamples` | `basics.RetryAnnotationTransformer` |
| `TestNGBasics.TestNG_AssertionExamples` | `basics.AssertionTest` |
| `TestNGBasics.TestNG_DependOnMethodExamples` | `basics.DependsOnMethodsTest` |
| `TestNGBasics.TestNG_ExcelDataProviderExamples` | `basics.ExcelDataProviderTest` |
| `TestNGBasics.TestNG_ExpectedExceptionsExamples` | `basics.ExpectedExceptionsTest` |
| `TestNGBasics.TestNG_GroupsExamples` | `basics.GroupsTest` |
| `TestNGBasics.TestNG_ITestListenersExamples` | `basics.LoggingTestListener` |
| `TestNGBasics.TestNG_ParametersExamples` | `basics.ParametersTest` |
| `TestNGBasics.TestNG_PriorityExamples` | `basics.PriorityTest` |
| `TestNGBasics.TestNG_RerunFailedTestCasesExamples` | `basics.RerunFailedTest` |
| `TestNGBasics.TestNG_RetryAnalyzerExamples` | `basics.RetryAnalyzer` |
| `TestNGBasics.TestNG_alwaysRunEnabledExamples` | `basics.AlwaysRunEnabledTest` |
| `TestNGBasics.TestNG_dataProviderExamples` | `basics.DataProviderTest` |
| `TestNGBasics.TestNG_invocationCountExamples` | `basics.InvocationCountTest` |
| `TestNGBasics.TestNG_threadPoolSize_TimeoutExamples` | `basics.ThreadPoolSizeTimeoutTest` |
| `TestNGBasics.TestNG_withoutPriorityExamples` | `basics.WithoutPriorityTest` |
| `interviewQuestions.Guess` | `interview.ExecutionOrderQuizTest` |
| `TestNG_SeleniumExamples.AlertExamples` | `selenium.AlertTest` |
| `TestNG_SeleniumExamples.ButtonExamples` | `selenium.ButtonTest` |
| `TestNG_SeleniumExamples.DropDownExamples` | `selenium.DropdownTest` |
| `TestNG_SeleniumExamples.EditFieldsExamples` | `selenium.EditFieldsTest` |
| `TestNG_SeleniumExamples.FrameExamples` | `selenium.FrameTest` |
| `TestNG_SeleniumExamples.JavaScriptExecutorExamples` | `selenium.JavaScriptExecutorTest` |
| `TestNG_SeleniumExamples.PageObjectExamples` | `selenium.PageObjectTest` |
| `TestNG_SeleniumExamples.ShadowDomExamples` | `selenium.ShadowDomTest` |
| `TestNG_SeleniumExamples.WaitExamples` | `selenium.WaitTest` |
| `TestNG_SeleniumExamples.WebTableExamples` | `selenium.WebTableTest` |
| `TestNG_SeleniumExamples.WindowExamples` | `selenium.WindowTest` |
| `TestNG_Maven.Cred` | `browser.BrowserStackConfig` |
| `TestNG_Maven.SetDeviceMode` | `browser.DeviceEmulationTest` |
| `TestNG_Maven.SimpleTest` | `browser.FirstBrowserTest` |
| `TestNG_Maven.UploadFiles` | `browser.FileUploadTest` |
| `myDriver.WrapperExamples` | `driver.WrapperTest` |
| `challenge.AlertSnap` | `challenges.AlertScreenshotTest` |
| `challenge.CreateLeadWithDataProvider_indices` | `challenges.CreateEmployeeDataProviderTest` |
| `challenge.DatePicker_KendoCalendar` | `challenges.DatePickerTest` |
| `challenge.DisableChromeNotification` | `challenges.DisableChromeNotificationsTest` |
| `challenge.DownloadFiles` | `challenges.ChromeDownloadTest` |
| `challenge.DownloadFiles2` | `challenges.GridDownloadTest` |
| `challenge.DownloadPDF` | `challenges.FirefoxPdfDownloadTest` |
| `challenge.SampleTest` | `challenges.GridNodeLookupTest` |
| `challenge.SampleTestHttpClient5` | `challenges.GridNodeLookupHttpClient5Test` |
| `challenge.SendEmailReport` | `challenges.SendEmailReportExample` |
| `challenge.UploadFileUsingFileDetector` | `challenges.MultipleFileUploadTest` |
| `challenge.ZoomPage` | `challenges.ZoomPageTest` |
| `dataBaseTesting.CreateLead` | `database.CreateEmployeeDatabaseTest` |
| `dataBaseTesting.DataBaseConnection` | `database.DatabaseUtils` |
| `dataBaseTesting.DataBaseConnectionTest` | `database.InMemoryDatabaseTest` |
| `gridScript.CrystalCruises` | `grid.GridLinkCountTest` |
| `gridScript.JqueryUi` | `grid.SauceLabsFrameTest` |
| `gridScript.Leaftaps` | `grid.GridFirefoxLoginTest` |

## Suites

Every suite moved from `TestNG XML Folder/` to `suites/`. Suites that already had kebab-case names
(`offline.xml`, `browser.xml`, `firefox.xml`, `desktop.xml`, `grid.xml`, `cloud.xml`, `live-sites.xml`,
`learning-failures.xml`, `parallel.xml`, `sequential.xml`) kept them.

| Old suite | New suite |
|-----------|-----------|
| `TestNG XML Folder/TestNG_AnnotationOrder.xml` | `suites/annotation-order.xml` |
| `TestNG XML Folder/TestNG_Assertion.xml` | `suites/assertion.xml` |
| `TestNG XML Folder/TestNG_DependOnMethod.xml` | `suites/depends-on-methods.xml` |
| `TestNG XML Folder/TestNG_ExpectedExceptions.xml` | `suites/expected-exceptions.xml` |
| `TestNG XML Folder/TestNG_Groups.xml` | `suites/groups.xml` |
| `TestNG XML Folder/TestNG_Parameters.xml` | `suites/parameters.xml` |
| `TestNG XML Folder/TestNG_Priority.xml` | `suites/priority.xml` |
| `TestNG XML Folder/TestNG_RerunFailedTestCases.xml` | `suites/rerun-failed-tests.xml` |
| `TestNG XML Folder/TestNG_alwaysRunEnabled.xml` | `suites/always-run-enabled.xml` |
| `TestNG XML Folder/TestNG_dataProvider.xml` | `suites/data-provider.xml` |
| `TestNG XML Folder/TestNG_invocationCount.xml` | `suites/invocation-count.xml` |
| `TestNG XML Folder/TestNG_threadPoolSize_Listeners.xml` | `suites/thread-pool-size-listeners.xml` |
| `TestNG XML Folder/TestNG_withoutPriority.xml` | `suites/without-priority.xml` |
| `TestNG XML Folder/parallel.xml`, `sequential.xml` | `suites/parallel.xml`, `suites/sequential.xml` |
| `TestNG_Maven/testng.xml` (removed in the first modernization PR) | `suites/testng.xml` (restored: the "run one class" suite) |

## Docs

| Old file | New file |
|----------|----------|
| `docs/FRAMEWORK-DESIGN.md` | `docs/framework-design.md` |
| `docs/INTERVIEW-PREP.md` | `docs/interview-prep.md` |
| `docs/LAPTOP-EXAMPLES.md` | `docs/laptop-files.md` |
| `docs/LEARNING-ROADMAP.md` | `docs/learning-roadmap.md` |
| `docs/LIVE-SITES.md` | `docs/live-sites.md` |
| `docs/MODERNIZATION-REPORT.md` | `docs/modernization-report.md` |
| `docs/SETUP-AND-TROUBLESHOOTING.md` | `docs/setup-and-troubleshooting.md` |
## Methods

Test methods with unclear names were renamed too. Data provider names (`"login"`, `"fetchData"`,
`"excelLogins"`) and the methods that suites list by name (`dropDown`, `uploadWithFirefox`,
`finishesWithinTwoSeconds`, ...) did not change.

| Class | Old method | New method |
|-------|------------|------------|
| `driver.Wrapper`, `driver.GenericWrapper` | `clickByid`, `clickBytag`, `takeSnap` | `clickById`, `clickByTag`, `takeScreenshot` |
| `database.DatabaseUtils` | `database(partyId)` | `printPersonByPartyId(partyId)` |
| `basics.AnnotationOrderTest` | `test1`, `test2` | `firstTest`, `secondTest` (same alphabetical order) |
| `basics.ExpectedExceptionsTest` | `test` | `throwsExpectedException` |
| `basics.RerunFailedTest` | `testcase1`, `testcase2` | `retryWithAnalyzer`, `retryWithTransformer` |
| `basics.ParametersTest` | `params` | `signInWithSuiteParameters` |
| `basics.DataProviderTest` | `getdata` (provider `"login"`) | `loginRows` (provider still `"login"`) |
| `interview.ExecutionOrderQuizTest` | `before`, `myTest` | `beforeSuite`, `testMethod` |
| `browser.FirstBrowserTest` | `f` | `homePageTitle` |
| `challenges.AlertScreenshotTest` | `alertSnap` | `screenshotWithAlertOpen` |
| `challenges.CreateEmployeeDataProviderTest` | `createLead`, `getData` | `createEmployee`, `employeeNames` |
| `database.CreateEmployeeDatabaseTest` | `createLead` | `createEmployeeAndCheckDatabase` |
| `challenges.ChromeDownloadTest` | `downloadFiles` | `downloadWithChromePrefs` |
| `challenges.GridDownloadTest` | `downloadFiles` | `downloadOnGrid` |
| `challenges.FirefoxPdfDownloadTest` | `downloadPDF` | `downloadPdfWithFirefoxProfile` |
| `challenges.GridNodeLookupTest`, `GridNodeLookupHttpClient5Test` | `test` | `printNodeAndDownload` |
| `challenges.MultipleFileUploadTest` | `upload` | `uploadTwoFiles` |
| `challenges.ZoomPageTest` | `zoom` | `zoomWithJavaScript` |
| `grid.GridFirefoxLoginTest` | `login` | `loginPageOnGrid` |
| `grid.SauceLabsFrameTest` | `frame` | `frameOnSauceLabs` |

## Not renamed, on purpose

- `src/test/resources/site/**`: the local copies keep the file and folder names of the live pages
  they copy (`theinternet/javascript_alerts.html`, `seleniumdev/formPage.html`,
  `seleniumdev/downloads/file_1.txt`), so a local path still matches its live address.
- `files/sample-upload-1.png`, `files/sample-upload-2.png`: already kebab-case; the upload tests
  check these exact names.
- Printed output and file names that a run writes (`ZoomPage1.png`, `Alert.png`, `img1.png`) and
  the BrowserStack session name.

## Restored from the old version

A check of the pre-modernization code (and the laptop branches) against `main` found a few things the
modernization had left out. They are back:

| Old item | Now |
|----------|-----|
| `TestNG_Maven/testng.xml`, the top-level "run one class" suite (removed in the first modernization PR; on the laptop it ran `challenge.ZoomPage`) | `suites/testng.xml`, running `challenges.ZoomPageTest` |
| `TestNG_Maven.SimpleTest`: the plain first test (own `ChromeDriver`, `@BeforeMethod`/`@AfterMethod`, `Assert.assertEquals` on the title) | `browser.PlainWebDriverTest`, in `browser.xml`; `browser.FirstBrowserTest` stays as the framework version |
| `TestNGBasics.TestNG_AssertionExamples` as it was, with hard and soft asserts that really fail | `basics.AssertionFailuresTest`, in `learning-failures.xml`; `basics.AssertionTest` stays as the version that passes |
| `Select.getWrappedElement()` from `dropDownExamples` | Back in `selenium.DropdownTest` |
| One suite per way to start the tests, each runnable on its own | Every topic suite now runs by itself in CI ("Suite ... on its own" in `build.yml`); the README lists them all |
