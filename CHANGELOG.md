# Changelog

## Unreleased

### Beginner kit (January 2027)

- The same beginner kit as in the other learning repositories:
  - `docs/learning/`: [start here](docs/learning/start-here.md), a [learning order](docs/learning/README.md)
    with Read, Run, Try and Check for each step, chapters 0 to 4 in plain English with a cricket comparison
    for every idea, a [chapter template](docs/learning/chapter-template.md) and a [glossary](docs/learning/glossary.md);
  - a worked example on a one-day chase: the test data `testdata/cricket-batters.csv`, the package `cricket`
    (`StrikeRate`, `Batter`, `Innings`, and `StrikeRateTest` and `InningsTest`: a `@DataProvider` from the CSV
    file, `smoke` and `regression` groups, `dependsOnMethods` and `expectedExceptions`) and
    `suites/cricket-worked-example.xml`, which `offline.xml` includes and CI also runs on its own. Teams and
    players are made up;
  - [cheat sheet](docs/cheat-sheet.md), [architecture](docs/architecture.md) with three Mermaid diagrams, an
    [enhancement plan](docs/enhancement-plan.md), and a "worked example" section in
    [interview-prep.md](docs/interview-prep.md).
- CI: new `docs.yml` (links and anchors, Markdown rules, Mermaid diagrams, actionlint) and `security.yml`
  (CodeQL for Java and the workflows, gitleaks on each change's commits, dependency review), and a test
  summary on the run's page after the offline, Allure, browser and Grid suites. The Grid job runs its two
  suites as two steps, so each gets its own summary.

### Audit fixes (December 29, 2026)

- `challenges.CreateEmployeeDataProviderTest` waits for OrangeHRM's form loading overlay to go
  before it clicks Save. The nightly live run on Dec 28 failed with `ElementClickInterceptedException`
  because the overlay was still covering the button. `database.CreateEmployeeDatabaseTest` had the same
  click and failed the same way on Dec 30; both now use `clickSaveWhenReady`.
- `LICENSE`: the repository now has the MIT licence, like the other learning repositories.
- `docs/interview-prep.md`: new first section, "How to explain this repo in an interview" (two-minute
  answer, design choices, one problem solved, follow-up questions, what I would improve), in the
  contents list and linked from the README's Documentation table.
- README: an MIT licence badge next to the other badges.

### Every common control and more TestNG features (December 2026)

- `suites/controls.xml`: 15 new classes in `selenium/`, one per control the browser examples did not
  cover yet: check boxes, radios, text areas, custom drop-down, nested frames and a form in an iframe,
  mouse actions, slider, keyboard, scrolling, dynamic elements, basic auth, links and broken images,
  paginated table, cookies and storage, screenshots, tooltips, geolocation. Live pages by default,
  local copies in `src/test/resources/site` (`PRACTICE_SITE=local`); `support.LocalSite` asks for the
  basic-auth demo login like the live site. CI runs them in Chrome and Firefox on both.
- `suites/testng-features.xml`: `@Factory` (constructor and method), `@BeforeGroups`/`dependsOnGroups`
  with `ITestContext`, `dataProviderClass`, `Iterator` and per-method data providers, and
  `ISuiteListener`, `IInvokedMethodListener`, `IMethodInterceptor`. CI starts it on its own.

### Restored from the old version (December 2026)

- `suites/testng.xml`: the old top-level `TestNG_Maven/testng.xml` "run one class" suite, removed in
  the first modernization PR, is back (it runs `challenges.ZoomPageTest`, as on the laptop).
- `browser.PlainWebDriverTest`: the plain first test from `TestNG_Maven.SimpleTest` (its own
  `ChromeDriver`, no `BaseTest`), in `browser.xml`.
- `basics.AssertionFailuresTest`: the original assertion lesson whose hard and soft asserts really
  fail, in `learning-failures.xml`.
- `selenium.DropdownTest` shows `Select.getWrappedElement()` again.
- CI starts every topic suite in `suites/` on its own (`build.yml`, "Suite ... on its own"); the
  two that fail on purpose are checked for exactly the expected failures. The README lists every
  suite, its old name in `TestNG XML Folder/` and how to run it.

### Naming convention (December 2026)

- Every package moved under `io.github.logeshlodi.testng` with a lowercase topic name:
  `TestNGBasics` → `basics`, `TestNG_SeleniumExamples` → `selenium`, `TestNG_Maven` → `browser`,
  `myDriver` → `driver`, `challenge` → `challenges`, `dataBaseTesting` → `database`,
  `gridScript` → `grid`, `interviewQuestions` → `interview`; `config`, `framework` and `support` kept
  their names.
- Classes end in their role, without underscores, for example `TestNG_PriorityExamples` →
  `PriorityTest`, `AlertExamples` → `AlertTest`, `DownloadFiles2` → `GridDownloadTest`,
  `SendEmailReport` → `SendEmailReportExample`, `Cred` → `BrowserStackConfig` (52 classes).
- `TestNG XML Folder/` (a name with spaces) became `suites/`, with kebab-case suite names
  (`TestNG_Priority.xml` → `suites/priority.xml`); the pom's default suite, CI and docs point there.
- Unclear method and variable names became descriptive (`clickByid` → `clickById`, `d` → `browser`,
  `el` → `finishElement`, `rs` → `resultSet`, `msg` → `reportMail`).
- Docs renamed to lowercase kebab-case (`docs/LEARNING-ROADMAP.md` → `docs/learning-roadmap.md`,
  `docs/LAPTOP-EXAMPLES.md` → `docs/laptop-files.md`); Maven `artifactId` is now `learn-testng`.
- The same tests run in every suite; no URL, locator or assertion changed. Full old → new list:
  `docs/migration-notes.md`. Entries below keep the names that were current at the time.

## Every example on a live practice site (December 2026)

- Browser examples open the public practice page they were written for by default
  (`support.Site`, `PRACTICE_SITE=live|local`); before, they only ever opened pages that existed
  only in this repository. The local copies in `src/test/resources/site/<site>/` now mirror those
  live pages, and the pull-request checks run on them (`PRACTICE_SITE=local`).
- Targets: the-internet.herokuapp.com, LeafGround's new `*.xhtml` pages, selenium.dev's test pages,
  jQuery UI, LetCode, the Leaftaps login page, OrangeHRM's demo. The Leaftaps create-lead lessons,
  failing live, now add an employee on OrangeHRM's demo. Full list: `docs/LIVE-SITES.md`.
- `live-sites.yml` runs every suite live (browser, Firefox, desktop on Xvfb, live-only, Grid, cloud),
  also on pull requests that change tests, and prints each step's results in the log and summary.
- Made runnable: `challenge.AlertSnap` (new `desktop.xml`, on a virtual screen), `gridScript.Leaftaps`
  (was in no suite), `UploadFiles.uploadWithFirefox` (was switched off), and the e-mail lesson
  (`SendEmailReportTest` builds the mail offline, no server).

## Laptop examples brought in (December 2026)

- From the `laptop-files`/`laptop-filess` branches: `challenge/ActiveNodeDeterminer` and
  `challenge/SampleTestHttpClient5`, a second way to find a session's Grid node with Apache
  HttpClient 5 (added to `grid.xml`); the laptop `threadPoolSize = 4` variant runs as
  `TestNG_threadPoolSize_TimeoutExamples.dropDownOnFourThreads` (in `browser.xml`), checked against the
  default 2-thread run by `poolSizeLimitsTheThreads`. HttpClient 5.7 added in test scope.
- New `docs/LAPTOP-EXAMPLES.md` maps each laptop edit to the modernized code.

## Project folder flattened (December 2026)

- The project files moved from the `TestNG_Maven/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 1.0.0 (December 2026), modernization

### Security
- Sauce Labs, BrowserStack, SMTP and database credentials read from environment variables
  (`config.Settings`) instead of code (#10, #11).

### Build
- Java 21, Selenium 4.55.0, TestNG 7.13.0, Jakarta Mail, AssertJ, H2; unused libraries removed;
  Surefire pinned to 3.5.6 for TestNG XML suites; Maven wrapper; enforcer (#11, #12).

### Examples
- Examples moved to `src/test/java` and run by Maven; every example asserts its result (#12).
- Local practice site replaces dead demo sites (#12).
- New lessons: waits, frames, windows, web tables, shadow DOM, JavaScriptExecutor, page objects,
  Excel data provider, JDBC with H2, device emulation, Grid downloads (#12).

### Framework
- `DriverFactory` (ThreadLocal, BROWSER, HEADLESS, GRID_URL), `BrowserType`, page objects, screenshot
  listener; keyword wrapper fixed (#12).

### CI
- GitHub Actions: offline suite on Ubuntu and Windows (Java 21, 25), headless Chrome and Firefox,
  Selenium Grid in Docker; weekly live-site and cloud run; Dependabot (#11, #12).

### Docs
- README, learning roadmap, interview preparation, framework design, setup and troubleshooting,
  modernization report, contributing and security guides (#13).

## 0.0.1 (November 2021)
- Initial TestNG and Selenium learning examples.
