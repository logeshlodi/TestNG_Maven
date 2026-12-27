# Modernization report

December 2026. The repo was modernized in three pull requests: #11 (security and build),
#12 (runnable examples, practice site, framework, Grid) and #13 (documentation), on top of #10
(Sauce Labs key out of the code).

## Executive summary

| Area | Before | After | Notes |
|------|-------:|------:|-------|
| **Overall** | **28/100** | **88/100** | |
| Learning quality | 50 | 90 | Same topics and packages, plus waits, frames, windows, tables, shadow DOM, JS, page objects, Excel, JDBC, Grid downloads; a 37-step roadmap |
| Enterprise readiness | 15 | 85 | Driver factory, ThreadLocal, configuration, page objects, CI on 3 platforms, Grid in Docker |
| Interview readiness | 30 | 90 | Questions and answers for 15 topics, scenario questions |
| Code quality | 30 | 85 | Every test asserts; no swallowed exceptions; no static driver; DRY wrapper |
| Maintainability | 20 | 85 | Pinned versions, wrapper, Dependabot, no generated files in git, no dependence on public demo sites in CI |
| Documentation quality | 5 | 90 | README, roadmap, interview prep, design, setup, this report |
| Security | 10 | 85 | No secrets in code; remaining risk is git history (see Risk report) |

What keeps it from 100: secrets remain in git history until the keys are rotated; live-site and cloud
tests depend on third parties; `Settings` has no per-environment properties files yet; no code-quality
gates (Checkstyle, SpotBugs) yet.

## Migration notes (1.0.0)

- **Run tests with Maven now.** `./mvnw test` runs `offline.xml`; pass `-Dsuite=...` for other suites.
  Examples are in `src/test/java` (same package names at the time; a later naming pass moved them
  under `io.github.logeshlodi.testng`, see [migration-notes.md](migration-notes.md)).
- **Java 21 is required.** Set `JAVA_HOME` accordingly.
- **Credentials move to environment variables** (README table). Old hard-coded values no longer work
  and must be rotated.
- **Renamed classes:** `alertExamples` → `AlertTest`, `buttonExamples` → `ButtonTest`,
  `dropDownExamples` → `DropdownTest`, `editFieldsExamples` → `EditFieldsTest`,
  `disableChromeNotification` → `DisableChromeNotificationsTest`.
- **Renamed suite:** `cloud-and-grid.xml` (phase 1 only) → `cloud.xml` and `grid.xml`.
- **Removed:** `testng.xml` (pointed at a class that never existed), `test-output/`, Eclipse files,
  committed screenshots, two copyrighted GIFs, CrossBrowserTesting example (service closed).
- **Eclipse users:** re-import as a Maven project; the IDE recreates its files.
- **Breaking for anyone importing `driver.GenericWrapper`:** `driver` is no longer static, and failed
  steps now throw instead of printing.

## Dependency report

| Dependency | Before | After | Change |
|------------|--------|-------|--------|
| Java | 1.8 | 21 | Upgraded (LTS) |
| selenium-java | 4.0.0-beta-3 | 4.55.0 | Upgraded |
| testng | 7.5.1 | 7.13.0 | Upgraded, test scope |
| assertj-core | | 3.27.7 | Added (test) |
| h2 | | 2.6.260 | Added (test), in-memory database lesson |
| angus-mail (Jakarta Mail) | javax.mail 1.5.0-b01 | 2.0.5 | Replaced (javax.mail retired) |
| mysql-connector-j | 9.7.0 | 9.7.0 | Unchanged, test scope |
| poi-ooxml | 5.4.0 (+ poi 5.4.0) | 5.5.1 | Upgraded; poi comes with it |
| commons-io | `[2.7,)` | | Removed (no longer used) |
| webdrivermanager | 6.1.0 | | Removed: Selenium Manager is built in |
| cucumber-java, cucumber-junit | 3.0.2 | | Removed: unused (Cucumber lives in the Cucumber_Learnings repo) |
| junit | 4.13.1 | | Removed: unused |
| extentreports | 3.1.5 | | Removed: unused |
| ashot | 1.5.4 | | Removed: unused |
| maven-surefire-plugin | 2.22.1 (config misplaced) | 3.5.6 | Upgraded and pinned: 3.6+ drops TestNG XML suites |
| maven-compiler-plugin | 3.8.0 | 3.15.0 | Upgraded |
| maven-enforcer-plugin | | 3.7.0 | Added: requires Java 21+, Maven 3.9+ |
| Maven wrapper | | 3.3.4 (Maven 3.9.11) | Added |
| GitHub Actions | | checkout v7, setup-java v6, upload-artifact v7 | Added |
| Selenium Grid images | | 4.55 | Added (docker-compose.yml) |

**Deprecated APIs replaced:** `ChromeOptions.setHeadless`, `FirefoxOptions.setHeadless`,
`DesiredCapabilities.setVersion`, `new FirefoxOptions(DesiredCapabilities)`, `options.merge(dc)` for
remote capabilities, `new URL(String)`, `WebElement.getAttribute`, `org.testng.internal.annotations.IAnnotationTransformer`,
`org.testng.Assert` (kept in one lesson with `@SuppressWarnings`), Grid 3 `/grid/api/testsession`,
`new JsonParser().parse`, `Class.forName` for JDBC drivers.

**Recommended next libraries (not added, to keep the repo small):** Allure for richer reports,
Testcontainers for a real MySQL, Checkstyle and SpotBugs for static analysis.

## File-by-file review

Paths are relative to the repository root. (Until December 2026 the project sat in a `TestNG_Maven/` subfolder.)
Class and folder names below are the current ones, after the naming pass described in
[migration-notes.md](migration-notes.md); Java paths are relative to `src/{main,test}/java/io/github/logeshlodi/testng`.

| File | Purpose | Problems found | Change and reason | Breaking |
|------|---------|----------------|-------------------|----------|
| `pom.xml` | Build | Java 8, 2021 Selenium beta, unused libraries, version range, Surefire config under the wrong plugin, FIXME url | Java 21, current versions, test scopes, enforcer, suite selection by `-Dsuite`, POI log config | Needs Java 21 |
| `.gitignore` | Ignore rules | Only `/target/` | Reports, screenshots, IDE files, local secrets | No |
| `.classpath`, `.project`, `.settings/` | Eclipse | IDE-specific, Java 1.8 | Removed; IDEs import the pom | Re-import |
| `test-output/` (115 files) | Old reports | Generated output in git | Removed | No |
| `snap/`, `snaps/` | Screenshots | Generated output | Removed; screenshots go to `target/screenshots` | No |
| `files/what.gif`, `files/yeah.gif` | Upload samples | Clips from TV shows (copyrighted) | Replaced by `sample-upload-1.png`, `sample-upload-2.png` made for the repo | Paths changed |
| `testng.xml` | Suite | Pointed at `TestNG_Maven.AppTest`, which doesn't exist | Removed | No |
| `suites/*.xml` | Topic suites | Class names, real-looking login values | Updated names, practice values; new offline, browser, firefox, grid, live-sites, cloud, learning-failures suites | No |
| `config/Settings.java` | New | | Env var → property → default; no secrets in code | |
| `framework/BrowserType.java`, `DriverFactory.java` | New | | Browser strategy, ThreadLocal factory, Grid support | |
| `framework/pages/*` | New | | Page objects with explicit waits and fluent methods | |
| `driver/GenericWrapper.java`, `Wrapper.java` | Keyword wrapper | Static shared driver; exceptions swallowed; duplicated methods; screenshots into a committed folder | Instance driver from the factory; failures propagate; shared helpers | Yes (see migration notes) |
| `basics/RetryAnnotationTransformer` | Retry for all tests | Internal TestNG interface (removed), raw types | Public `org.testng.IAnnotationTransformer`, `@Override` | No |
| `basics/AssertionTest` | Hard/soft asserts | Failed on purpose, so no suite could include it | Asserts that hard/soft asserts fail correctly; adds AssertJ | No |
| `basics/RetryAnalyzer`, `RerunFailedTest` | Retries | Always failing; limit 4 | Fails twice then passes; limit 2; explains reporting | No |
| `basics/AlwaysRunEnabledTest` | alwaysRun | Typo'd class name in `dependsOnMethods` | Fixed; moved to `learning-failures.xml` | No |
| `basics/ParametersTest` | XML parameters | letcode.in, NPE for unknown browser, no assertion | Practice login page, `BrowserType`, `@Optional`, assertion | No |
| `basics/DataProviderTest` | Data provider | letcode.in, parallel rows with unsafe drivers, no assertion | Expected outcome per row, ThreadLocal drivers | No |
| `basics/InvocationCountTest`, `ThreadPoolSizeTimeoutTest` | Repeats, threads | Dead leafground page, 80 duplicated lines each | Page object, assertion, `timeOut` pitfall explained | No |
| `basics/ExcelDataProviderTest` | New | | Excel data with Apache POI | |
| `basics/LoggingTestListener` | Listener | Missing `@Override` | Added, documented | No |
| Other `basics/*` | Order, priority, groups, dependencies | None | Moved to `src/test/java` | No |
| `selenium/{Alert,Button,Dropdown,EditFields}Test` (4) | Selenium basics | Dead leafground pages, lower-case class names, no assertions, implicit waits, `getAttribute`; edit-field example checked `isEnabled()` on a label | Practice pages, renamed, AssertJ, explicit waits, `getDomProperty` | Class names |
| `selenium/{Wait,Frame,Window,WebTable,ShadowDom,JavaScriptExecutor,PageObject}Test` | New | | Missing topics in the learning order | |
| `challenges/AlertScreenshotTest` | Robot screenshot | IRCTC page changed | Practice alert page; skips without a screen | No |
| `challenges/DatePickerTest` | Calendar | Telerik demo changed; `//tr` searched the whole page; `Thread.sleep` | Practice calendar, `.//td`, explicit wait | No |
| `challenges/ChromeDownloadTest`, `FirefoxPdfDownloadTest` | Downloads | win-rar.com, enos.itcollege.ee, one user's Windows path, removed `setHeadless`, typo'd prefs, no check | Practice downloads into `target/downloads`, minimal prefs, file assertions | No |
| `challenges/GridDownloadTest`, `GridNodeLookupTest` | Grid | LAN IPs, Grid 3 API, Apache HttpClient and Gson not on classpath, DesiredCapabilities | `GRID_URL`, Grid 4 GraphQL, managed downloads with `downloadFile` | No |
| `challenges/MultipleFileUploadTest`, `ZoomPageTest` | Upload, zoom | files.fm, jqueryui.com, committed screenshots | Practice pages, assertions | No |
| `challenges/DisableChromeNotificationsTest` | Chrome options | Options changed after start; never quit; `main` method | Test that shows prompt vs denied | Renamed |
| `challenges/SendEmailReportExample` | E-mail report | SMTP password and another person's addresses in code, javax.mail, laptop path | Jakarta Mail, settings from env, relative report path | No |
| `challenges/CreateEmployeeDataProviderTest`, `database/CreateEmployeeDatabaseTest` | Leaftaps CRM | No assertions | Assertions, `live` group, `BaseTest` | No |
| `database/DatabaseUtils` | JDBC | Server IP and login in code, SQL concatenation (injection), leaked connections | Env settings, `PreparedStatement`, try-with-resources | No |
| `database/InMemoryDatabaseTest` | New | | Offline JDBC with H2, injection check | |
| `grid/GridLinkCountTest` | Grid | Site gone | Counts links on the practice site via Grid | No |
| `grid/SauceLabsFrameTest` | Sauce Labs | Key in code (fixed in #10), DesiredCapabilities, never quit | Options with `platformName`, quits, `cloud` group | No |
| `grid/GridFirefoxLoginTest` | Grid Firefox | Commented Sauce key (removed in #10), DesiredCapabilities | `GRID_URL`, assertion | No |
| `browser/BrowserStackConfig` | BrowserStack | Empty constants | Reads `BROWSERSTACK_*` | No |
| `browser/FileUploadTest` | Upload 3 ways | naukri.com, removed `setHeadless`, someone else's name in capabilities | Practice page locally, the-internet on BrowserStack | No |
| `browser/DeviceEmulationTest` | Device test | CrossBrowserTesting closed; NPE without env | Chrome mobile emulation | No |
| `browser/FirstBrowserTest` | First test | Hard-coded `E:\...\chromedriver.exe`, toolsqa title changed | Selenium Manager, practice page | No |
| `support/*` | New | | Practice web server, base test, screenshot listener | |
| `src/test/resources/site/*`, `testdata/logins.xlsx` | New | | Practice pages, Excel data | |
| `docker-compose.yml` | New | | Grid 4.55 hub + Chrome + Firefox | |
| `.github/workflows/build.yml`, `live-sites.yml`, `dependabot.yml` | New | No CI before | CI on every push/PR; weekly live checks; dependency updates | |
| `README.md`, `docs/*` | Docs | README was one line | Full documentation | |

## Code quality report

- **Duplicate code:** the dropdown flow was copied three times (~80 lines each) and the wrapper had
  twelve near-identical try/catch methods. Now one page object and two private helpers.
- **Complexity:** methods are short; the longest is the dropdown lesson, kept long on purpose to show
  every `Select` API in one place.
- **Naming:** class names follow UpperCamelCase. Package names (`TestNGBasics`, `TestNG_Maven`) were
  kept at first to preserve the learning structure; the later naming pass made them lower case under
  `io.github.logeshlodi.testng` and gave every class a role suffix (`...Test`, `...Example`).
- **Test quality:** before, no browser example asserted anything, so they could only fail by
  exception. Now every test asserts its outcome; tests are isolated (fresh browser per method).
- **Coverage observations:** every lesson class runs in at least one CI suite except `AlertScreenshotTest`
  (needs a screen), the live-site and cloud tests (weekly workflow), and `SendEmailReportExample` (a utility
  with a `main` method, needs an SMTP account).

## Validation results

Local runs (Java 21, Linux, Selenium Grid 4.55 in Docker because the sandbox has no browser) and
GitHub Actions:

| Suite | Local | CI |
|-------|-------|----|
| `offline.xml` | 36 run, 0 failed, 4 skipped (planned retries) | Pass on Ubuntu + Windows, Java 21 and 25 |
| `browser.xml`, Chrome | 37 run, 0 failed, 3 skipped (local-browser-only, run on Grid) | 37 run, 0 failed, 1 skipped (`AlertScreenshotTest`) |
| `browser.xml`, Firefox | 37 run, 0 failed, 6 skipped (Chrome-only, local-only) | 37 run, 0 failed, 5 skipped |
| `firefox.xml` | Skipped on Grid by design | 1 passed |
| `grid.xml` | 3 passed | 3 passed |
| Topic suites (one per topic, such as `priority.xml`, plus `parallel.xml`, `sequential.xml`) | All pass except `always-run-enabled.xml` (fails on purpose) | Covered through the suites above |
| `live-sites.xml`, `cloud.xml` | Not run (no internet from the sandbox, no cloud accounts) | Weekly workflow, available after merge |

Sites checked on 23 Dec 2026: Leaftaps login, jqueryui.com, leafground.com (new site; the old
`/pages/*.html` are gone), the-internet.herokuapp.com upload/download are up. letcode.in,
files.fm, win-rar, the Telerik demo and toolsqa are no longer used.

Update, 26 Dec 2026: the browser examples above ran only on this repository's own pages. They now
open live practice sites by default and the local pages became copies of those sites; the live run
passes every browser example. See [live-sites.md](live-sites.md).

## Compatibility report

| Item | Supported |
|------|-----------|
| Java | 21 and newer (CI: 21, 25) |
| Maven | 3.9+ (wrapper pins 3.9.11) |
| Gradle | Not used |
| Node | Not used |
| Browsers | Chrome, Firefox, Edge (current stable); Grid images 4.55 |
| OS | Linux, Windows (CI); macOS expected to work (not in CI) |

## Risk report

**High**
- Credentials that were committed (Sauce Labs key since 2021, an SMTP password, a database login) stay
  in git history. Rotate them; consider rewriting history.

**Medium**
- The live run depends on public practice sites (the-internet, LeafGround, selenium.dev, jQuery UI,
  LetCode, Leaftaps, OrangeHRM's demo) and their demo logins; it does not block merges.
- Surefire is pinned to 3.5.x; a future TestNG or Java change could force moving to the JUnit
  Platform runner, which needs a different way to select TestNG XML suites.
- Third-party material: `GridNodeLookupTest`, `DatePickerTest` and `SendEmailReportExample` look like
  they started from code published elsewhere (`SendEmailReportExample` carried another person's e-mail
  addresses). All three were rewritten, and the copyrighted GIFs were replaced. The repo has no licence
  file, so others may not reuse it until the owner picks one.

**Low**
- Selenium Manager downloads drivers at run time; offline machines need `SE_OFFLINE` and local drivers.
- `docker-compose.yml` host networking works on Linux only; Docker Desktop needs the documented change.

## Future improvements

**High priority**
- Rotate leaked credentials; choose a licence; add repository description and topics.

**Medium priority**
- Properties files per environment read by `Settings`.
- Checkstyle and SpotBugs in CI; Allure report published as a CI artifact.
- Testcontainers MySQL for the database lesson.

**Nice to have**
- Relative locators, WebDriver BiDi (console and network events), Actions (drag and drop, keyboard).
- Accessibility checks with axe-core; visual comparison.
- Edge in the CI matrix; a Kubernetes Grid example.
