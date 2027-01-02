# learn-testng

[![Build and test](https://github.com/logeshlodi/learn-testng/actions/workflows/build.yml/badge.svg)](https://github.com/logeshlodi/learn-testng/actions/workflows/build.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

A learning repository for **TestNG** and **Selenium WebDriver** with **Maven**, from the first
`@Test` to a small enterprise-style framework running on a Selenium Grid in CI. Every example is a
runnable test that checks its result, and every topic ends with interview questions.

## New here? Start with the beginner kit

Never tested software, or never written Java? Go to **[Start here](docs/learning/start-here.md)**. It
picks a path for you (school student, fresher, manual tester, automation engineer) and tells you what
to skip for now.

| You want | Read |
| --- | --- |
| The order to learn in, step by step | [Learning order](docs/learning/README.md): Read, Run, Try and Check for each step |
| Your first real tests, explained slowly | [Worked example: the cricket scorecard](docs/learning/worked-example-cricket.md) |
| Plain-English chapters with cricket comparisons | [Chapter 0: start from zero](docs/learning/00-start-from-zero.md) to [Chapter 4](docs/learning/04-grid-cloud-ci-reports.md) |
| Commands and code on one page | [Cheat sheet](docs/cheat-sheet.md) |
| Any word you do not know | [Glossary](docs/learning/glossary.md) |
| How the parts fit together | [Architecture](docs/architecture.md): three diagrams |
| What to improve next | [Enhancement plan](docs/enhancement-plan.md) |

## Learning objectives

- Write and organise TestNG tests: annotations, priority, dependencies, groups, suites.
- Drive browsers with Selenium 4: locators, waits, alerts, frames, windows, shadow DOM, files.
- Build data-driven tests from code, XML parameters and Excel.
- Run tests in parallel safely and on a Selenium Grid or a cloud provider.
- Design a maintainable framework: configuration, driver factory, page objects, listeners.
- Explain all of it in an interview.

## Technology stack

| Area | Choice |
|------|--------|
| Language | Java 21 (LTS) |
| Build | Maven 3.9 with the Maven wrapper |
| Test framework | TestNG 7.13 (suites in XML), AssertJ for assertions |
| Browser automation | Selenium 4.55 with Selenium Manager (no driver downloads by hand) |
| Data | Apache POI (Excel), H2 in-memory database, MySQL connector |
| Grid | Selenium Grid 4.55 in Docker (`docker-compose.yml`) |
| Cloud | Sauce Labs, BrowserStack (optional, your account) |
| CI | GitHub Actions (Ubuntu, Windows; Chrome, Firefox; Grid), Dependabot |

## Quick start

```bash
git clone https://github.com/logeshlodi/learn-testng.git
cd learn-testng
./mvnw test                                            # offline TestNG basics, no browser needed
./mvnw test -Dsuite=suites/browser.xml                 # every Selenium example in Chrome, on live practice sites
```

On Windows use `mvnw.cmd`. You need Java 21+; the wrapper downloads Maven. Reports land in
`target/surefire-reports/index.html`.

## Architecture

```
test (src/test/java) ──► BaseTest ──► DriverFactory ──► BrowserType ──► Chrome / Firefox / Edge
       │                                   │                                 (local or Grid)
       │                                   └── Settings: BROWSER, HEADLESS, GRID_URL
       ├──► page objects (framework/pages) ──► live practice site, or its local copy (support/Site, LocalSite)
       └──► listeners: screenshot on failure, retries
```

Browser examples open the public practice page they were written for (the-internet.herokuapp.com,
LeafGround, Selenium's own test pages, jQuery UI, LetCode, TestLeaf's Leaftaps, OrangeHRM's demo). Each page also
has a small local copy in `src/test/resources/site`, served inside the test run, with the same ids
and texts: `PRACTICE_SITE=local` runs the same tests offline, which is what the pull-request checks
do so a demo site that is down can't block a merge. Which page each example uses:
[docs/live-sites.md](docs/live-sites.md). Design: [docs/framework-design.md](docs/framework-design.md).

## Folder structure

```
learn-testng/                    repository root, the Maven project
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/        Maven wrapper
├── docker-compose.yml           Selenium Grid (hub, Chrome, Firefox)
├── suites/                      TestNG suite XMLs (was TestNG XML Folder/): one per topic, plus offline, browser, grid, cloud
├── files/                       sample files for upload examples
└── src/
    ├── main/java/io/github/logeshlodi/testng/
    │   ├── config/              Settings: environment variables and -D properties
    │   ├── framework/           DriverFactory, BrowserType, pages/
    │   └── driver/              keyword-style wrapper
    └── test/
        ├── java/io/github/logeshlodi/testng/
        │   ├── cricket/         the beginner worked example: strike rate and an innings, ball by ball
        │   ├── basics/          annotations, priority, groups, asserts, data, retries, parallel
        │   ├── selenium/        locators, dropdowns, alerts, waits, frames, windows, tables…
        │   ├── challenges/      downloads, uploads, calendars, notifications, Grid
        │   ├── database/        JDBC with H2 and MySQL
        │   ├── grid/            Selenium Grid and Sauce Labs
        │   ├── interview/       execution-order puzzle
        │   ├── driver/          wrapper example
        │   ├── browser/         first test, uploads, device emulation, BrowserStack
        │   └── support/         live or local site (Site), local server, BaseTest, screenshot listener
        └── resources/
            ├── site/                    local copies of the live practice pages, one folder per site
            └── testdata/                Excel and CSV data
docs/                            roadmap, interview prep, design, setup, modernization report
.github/                         CI workflows, Dependabot, templates
```

Every package sits under `io.github.logeshlodi.testng`; the docs shorten names to the part after
it, for example `selenium.WaitTest`. Class names end in their role: `...Test` for a test class,
`...Page` for a page object, `...Example` for a `main()` program, `...Listener`, `...Config`,
`...Utils`. Suites are named for what they run (`suites/priority.xml`). Old names and their new
ones: [docs/migration-notes.md](docs/migration-notes.md).

## Running tests

| Command | Runs |
|---------|------|
| `./mvnw test` | `offline.xml`: TestNG basics, assertions, retries, Excel, JDBC (no browser) |
| `./mvnw test -Dsuite=suites/cricket-worked-example.xml` | The beginner [cricket worked example](docs/learning/worked-example-cricket.md) (no browser) |
| `./mvnw test -Dsuite=suites/browser.xml` | All browser examples, on the live practice sites |
| `./mvnw test -Dsuite=suites/browser.xml -DPRACTICE_SITE=local` | The same on the local copies (no internet) |
| `./mvnw test -Dsuite=suites/groups.xml` | One topic suite (all of them: [Suite XML files](#suite-xml-files-one-per-way-to-start-the-tests)) |
| `./mvnw test -Dtest=DropdownTest` | One class |
| `./mvnw test -Dtest=WaitTest#fluentWait` | One method |
| `./mvnw test -Dsuite=suites/firefox.xml` | Firefox examples (profile download, upload) |
| `HEADLESS=false ./mvnw test -Dsuite=suites/desktop.xml` | Robot screenshot with an alert open (needs a screen; `xvfb-run -a` on a Linux server) |
| `./mvnw test -Dsuite=suites/grid.xml` | Grid examples (needs `GRID_URL`) |
| `./mvnw test -Dsuite=suites/live-sites.xml` | Create records in OrangeHRM's public demo (live only) |
| `./mvnw test -Dsuite=suites/cloud.xml` | Sauce Labs, BrowserStack (your accounts) |
| `./mvnw test -Dsuite=suites/learning-failures.xml` | Tests that fail on purpose, to read failure reports |
| `./mvnw test -Dsuite=suites/controls.xml` | One example for every common web control (check boxes to geolocation), on the live practice sites |
| `./mvnw test -Dsuite=suites/testng-features.xml` | More TestNG features: factories, `dependsOnGroups`, data-provider classes, listeners and interceptors |
| `./mvnw test -Dsuite=suites/test-design.xml` | Test design techniques: partitions, boundaries, a decision table, state transitions, pairwise ([notes](docs/test-design-techniques.md)) |

## Suite XML files: one per way to start the tests

All TestNG suite files live in **[`suites/`](suites/)** at the repository root. Before December 2026
they were in `TestNG_Maven/TestNG XML Folder/` (and one `TestNG_Maven/testng.xml`); every one of them
is still here, with the same classes, groups, parameters, listeners and parallel settings, only
renamed to kebab-case. Run any of them with `./mvnw test -Dsuite=suites/<file>`, or right-click the
file in Eclipse or IntelliJ and choose Run. CI starts each topic suite on its own (the "Suite ... on
its own" checks in `build.yml`).

| Suite (old name) | What it shows | Run it |
|------------------|---------------|--------|
| `suites/annotation-order.xml` (`TestNG_AnnotationOrder.xml`) | Order of `@BeforeSuite` ... `@AfterSuite` | `./mvnw test -Dsuite=suites/annotation-order.xml` |
| `suites/priority.xml` (`TestNG_Priority.xml`) | `priority` decides the order | `./mvnw test -Dsuite=suites/priority.xml` |
| `suites/without-priority.xml` (`TestNG_withoutPriority.xml`) | Default order: alphabetical | `./mvnw test -Dsuite=suites/without-priority.xml` |
| `suites/depends-on-methods.xml` (`TestNG_DependOnMethod.xml`) | `dependsOnMethods`, skipped dependants | `./mvnw test -Dsuite=suites/depends-on-methods.xml` |
| `suites/always-run-enabled.xml` (`TestNG_alwaysRunEnabled.xml`) | `alwaysRun`, `enabled = false` (one test fails on purpose) | `./mvnw test -Dsuite=suites/always-run-enabled.xml` |
| `suites/expected-exceptions.xml` (`TestNG_ExpectedExceptions.xml`) | `expectedExceptions` | `./mvnw test -Dsuite=suites/expected-exceptions.xml` |
| `suites/assertion.xml` (`TestNG_Assertion.xml`) | Hard and soft asserts | `./mvnw test -Dsuite=suites/assertion.xml` |
| `suites/groups.xml` (`TestNG_Groups.xml`) | `<groups>`: include `Sanity`, exclude `Regression` | `./mvnw test -Dsuite=suites/groups.xml` |
| `suites/parameters.xml` (`TestNG_Parameters.xml`) | `<parameter>` at suite and test level, the same test in Chrome and Firefox, `parallel="classes"` | `./mvnw test -Dsuite=suites/parameters.xml` |
| `suites/data-provider.xml` (`TestNG_dataProvider.xml`) | `@DataProvider` with `parallel` and `indices` | `./mvnw test -Dsuite=suites/data-provider.xml` |
| `suites/invocation-count.xml` (`TestNG_invocationCount.xml`) | `invocationCount` | `./mvnw test -Dsuite=suites/invocation-count.xml` |
| `suites/thread-pool-size-listeners.xml` (`TestNG_threadPoolSize_Listeners.xml`) | `threadPoolSize`, `timeOut`, a `<listeners>` block | `./mvnw test -Dsuite=suites/thread-pool-size-listeners.xml` |
| `suites/rerun-failed-tests.xml` (`TestNG_RerunFailedTestCases.xml`) | Retries: `retryAnalyzer` and an annotation transformer as listeners | `./mvnw test -Dsuite=suites/rerun-failed-tests.xml` |
| `suites/parallel.xml` (`parallel.xml`) | Four Selenium classes in parallel (`parallel="classes"`, `thread-count="5"`) | `./mvnw test -Dsuite=suites/parallel.xml` |
| `suites/sequential.xml` (`sequential.xml`) | The same four classes one after another | `./mvnw test -Dsuite=suites/sequential.xml` |
| `suites/testng.xml` (`TestNG_Maven/testng.xml`) | The "run one class" suite: change the class inside to run any single example | `./mvnw test -Dsuite=suites/testng.xml` |
| `suites/learning-failures.xml` | Tests that fail on purpose, to read failure reports | `./mvnw test -Dsuite=suites/learning-failures.xml` |
| `suites/offline.xml` | Default for `./mvnw test`: all TestNG basics without a browser | `./mvnw test` |
| `suites/test-design.xml` | Equivalence partitions, boundary values, decision table, state transitions, pairwise | `./mvnw test -Dsuite=suites/test-design.xml` |
| `suites/cricket-worked-example.xml` (new, Jan 2027) | The beginner worked example: a `@DataProvider` from a CSV file, `smoke` and `regression` groups, `dependsOnMethods`, `expectedExceptions` ([walk-through](docs/learning/worked-example-cricket.md)) | `./mvnw test -Dsuite=suites/cricket-worked-example.xml` |
| `suites/controls.xml` (new, Dec 2026) | Every common web control: check boxes, radios, text areas, custom drop-down, nested frames, mouse actions, slider, keyboard, scrolling, dynamic elements, basic auth, broken links and images, paginated table, cookies, screenshots, tooltips, geolocation ([list](docs/live-sites.md#every-common-control-added-december-2026)) | `./mvnw test -Dsuite=suites/controls.xml` |
| `suites/testng-features.xml` (new, Dec 2026) | `@Factory`, `@BeforeGroups`/`dependsOnGroups`, `ITestContext`, `dataProviderClass`, `Iterator` and per-method providers, `ISuiteListener`, `IInvokedMethodListener`, `IMethodInterceptor` | `./mvnw test -Dsuite=suites/testng-features.xml` |
| `suites/browser.xml`, `firefox.xml`, `desktop.xml` | All browser examples; Firefox-only; needs a screen | see [Running tests](#running-tests) |
| `suites/grid.xml`, `cloud.xml`, `live-sites.xml` | Selenium Grid; Sauce Labs and BrowserStack; OrangeHRM demo | see [Running tests](#running-tests) |

The suites that open a browser use Chrome by default (`BROWSER=firefox` for Firefox) and the live
practice sites (`PRACTICE_SITE=local` for the local copies, no internet needed).

## Configuration

Settings come from environment variables or `-D` properties with the same name (`config.Settings`).

| Setting | Default | Meaning |
|---------|---------|---------|
| `BROWSER` | `chrome` | `chrome`, `firefox` or `edge` |
| `HEADLESS` | `true` on CI, `false` locally | Run without a visible window |
| `GRID_URL` | not set | Run on a Selenium Grid, e.g. `http://localhost:4444` |
| `PRACTICE_SITE` | `live` | `live`: the public practice sites; `local`: their copies in `src/test/resources/site` |
| `SITE_HOST`, `SITE_PORT` | `localhost`, any free port | How browsers reach the local copies |

Accounts, needed only by the examples that use them (they skip themselves otherwise):

| Example | Settings |
|---------|----------|
| `grid.SauceLabsFrameTest` (Sauce Labs) | `SAUCE_USERNAME`, `SAUCE_ACCESS_KEY` |
| `browser.FileUploadTest` (BrowserStack) | `BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY` |
| `challenges.SendEmailReportExample` | `SMTP_USER`, `SMTP_PASSWORD`, `REPORT_MAIL_TO`, optional `SMTP_HOST`, `SMTP_PORT`, `REPORT_PATH` |
| `database.DatabaseUtils` | `DB_URL`, `DB_USER`, `DB_PASSWORD` |

No password or key lives in this repo. In CI, store them as repository secrets.

## Selenium Grid in Docker

```bash
docker compose up -d                                   # UI at http://localhost:4444/ui
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml
docker compose down
```

The compose file uses host networking (Linux). On Docker Desktop, see the comment at its top.

## Reports

- `target/surefire-reports/index.html`: TestNG's full report.
- `target/surefire-reports/emailable-report.html`: one-page summary.
- `target/screenshots/`: screenshots of failed browser tests.
- `target/allure-results/`: Allure results from every run; build the HTML report as
  [docs/allure-reports.md](docs/allure-reports.md) shows.
- CI keeps all of these as artifacts on each run.

## Documentation

| Guide | What's in it |
|-------|--------------|
| [Beginner kit](docs/learning/start-here.md) | Start here, learning order, chapters 0 to 4, cricket worked example, glossary |
| [Cheat sheet](docs/cheat-sheet.md) | Commands, annotations, `@Test` attributes, data, asserts and suite XML on one page |
| [Architecture](docs/architecture.md) | Three diagrams: the parts, one test run, what CI does |
| [Enhancement plan](docs/enhancement-plan.md) | Where the repository stands and what to improve next |
| [Learning roadmap](docs/learning-roadmap.md) | 37 steps from installation to CI, with the file and command for each |
| [Interview preparation](docs/interview-prep.md) | Beginner to advanced questions with answers for 15 topics, scenarios |
| [How to explain this repo](docs/interview-prep.md#how-to-explain-this-repo-in-an-interview) | A two-minute answer, design choices, one problem solved and follow-up questions |
| [Framework design](docs/framework-design.md) | Why each piece exists, when not to use it, trade-offs |
| [Setup and troubleshooting](docs/setup-and-troubleshooting.md) | Install, IDEs (IntelliJ, Eclipse, VS Code), Docker, CI, common errors |
| [Modernization report](docs/modernization-report.md) | What changed in December 2026 and why, validation results, risks |
| [Live practice sites](docs/live-sites.md) | Which public page each example opens, how CI runs them, what changed in December 2026 |
| [More ways: laptop examples](docs/laptop-files.md) | Earlier laptop examples kept as a second approach next to the modernized ones |
| [Migration notes](docs/migration-notes.md) | Old and new names of every package, class, suite and doc after the December 2026 naming pass |
| [Allure reports](docs/allure-reports.md) | Lesson 38: steps, attachments, labels and categories, how to build the report, interview questions |

## Best practices shown here

- No secrets in code; settings from the environment.
- One browser per test and per thread; always quit in `@AfterMethod(alwaysRun = true)`.
- Explicit waits, never `Thread.sleep` or mixed implicit waits.
- Page objects for the app, assertions in tests.
- Tests on real practice sites by default, local copies for the fast pull-request checks, and a
  non-blocking live run on pull requests and every week.
- Pinned dependency versions, Maven wrapper, Dependabot.

## Future enhancements

Per-environment properties files, Allure reports, Checkstyle and SpotBugs in CI, Testcontainers MySQL,
relative locators and WebDriver BiDi lessons, accessibility checks. See the
[modernization report](docs/modernization-report.md#future-improvements).

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).

## License

[MIT](LICENSE).
