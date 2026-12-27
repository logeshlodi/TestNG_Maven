# TestNG_Maven

[![Build and test](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml/badge.svg)](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml)
![Java 21](https://img.shields.io/badge/Java-21-blue)
![Selenium 4.55](https://img.shields.io/badge/Selenium-4.55-43B02A)
![TestNG 7.13](https://img.shields.io/badge/TestNG-7.13-orange)

A learning repository for **TestNG** and **Selenium WebDriver** with **Maven**, from the first
`@Test` to a small enterprise-style framework running on a Selenium Grid in CI. Every example is a
runnable test that checks its result, and every topic ends with interview questions.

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
git clone https://github.com/logeshlodi/TestNG_Maven.git
cd TestNG_Maven
./mvnw test                                            # offline TestNG basics, no browser needed
./mvnw test -Dsuite="TestNG XML Folder/browser.xml"   # every Selenium example in Chrome, on live practice sites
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
[docs/LIVE-SITES.md](docs/LIVE-SITES.md). Design: [docs/FRAMEWORK-DESIGN.md](docs/FRAMEWORK-DESIGN.md).

## Folder structure

```
TestNG_Maven/                    repository root, the Maven project
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/        Maven wrapper
├── docker-compose.yml           Selenium Grid (hub, Chrome, Firefox)
├── TestNG XML Folder/           suites (offline, browser, grid, cloud, one per topic)
├── files/                       sample files for upload examples
└── src/
    ├── main/java/
    │   ├── config/              Settings: environment variables and -D properties
    │   ├── framework/           DriverFactory, BrowserType, pages/
    │   └── myDriver/            keyword-style wrapper
    └── test/
        ├── java/
        │   ├── TestNGBasics/            annotations, priority, groups, asserts, data, retries, parallel
        │   ├── TestNG_SeleniumExamples/ locators, dropdowns, alerts, waits, frames, windows, tables…
        │   ├── challenge/               downloads, uploads, calendars, notifications, Grid
        │   ├── dataBaseTesting/         JDBC with H2 and MySQL
        │   ├── gridScript/              Selenium Grid and Sauce Labs
        │   ├── interviewQuestions/      execution-order puzzle
        │   ├── myDriver/                wrapper example
        │   ├── TestNG_Maven/            first test, uploads, device emulation, BrowserStack
        │   └── support/                 live or local site (Site), local server, BaseTest, screenshot listener
        └── resources/
            ├── site/                    local copies of the live practice pages, one folder per site
            └── testdata/                Excel data
docs/                            roadmap, interview prep, design, setup, modernization report
.github/                         CI workflows, Dependabot, templates
```

## Running tests

| Command | Runs |
|---------|------|
| `./mvnw test` | `offline.xml`: TestNG basics, assertions, retries, Excel, JDBC (no browser) |
| `./mvnw test -Dsuite="TestNG XML Folder/browser.xml"` | All browser examples, on the live practice sites |
| `./mvnw test -Dsuite="TestNG XML Folder/browser.xml" -DPRACTICE_SITE=local` | The same on the local copies (no internet) |
| `./mvnw test -Dsuite="TestNG XML Folder/TestNG_Groups.xml"` | One topic suite |
| `./mvnw test -Dtest=DropDownExamples` | One class |
| `./mvnw test -Dtest=WaitExamples#fluentWait` | One method |
| `./mvnw test -Dsuite="TestNG XML Folder/firefox.xml"` | Firefox examples (profile download, upload) |
| `HEADLESS=false ./mvnw test -Dsuite="TestNG XML Folder/desktop.xml"` | Robot screenshot with an alert open (needs a screen; `xvfb-run -a` on a Linux server) |
| `./mvnw test -Dsuite="TestNG XML Folder/grid.xml"` | Grid examples (needs `GRID_URL`) |
| `./mvnw test -Dsuite="TestNG XML Folder/live-sites.xml"` | Create records in OrangeHRM's public demo (live only) |
| `./mvnw test -Dsuite="TestNG XML Folder/cloud.xml"` | Sauce Labs, BrowserStack (your accounts) |
| `./mvnw test -Dsuite="TestNG XML Folder/learning-failures.xml"` | Tests that fail on purpose, to read failure reports |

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
| `gridScript.JqueryUi` (Sauce Labs) | `SAUCE_USERNAME`, `SAUCE_ACCESS_KEY` |
| `TestNG_Maven.UploadFiles` (BrowserStack) | `BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY` |
| `challenge.SendEmailReport` | `SMTP_USER`, `SMTP_PASSWORD`, `REPORT_MAIL_TO`, optional `SMTP_HOST`, `SMTP_PORT`, `REPORT_PATH` |
| `dataBaseTesting.DataBaseConnection` | `DB_URL`, `DB_USER`, `DB_PASSWORD` |

No password or key lives in this repo. In CI, store them as repository secrets.

## Selenium Grid in Docker

```bash
docker compose up -d                                   # UI at http://localhost:4444/ui
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite="TestNG XML Folder/grid.xml"
docker compose down
```

The compose file uses host networking (Linux). On Docker Desktop, see the comment at its top.

## Reports

- `target/surefire-reports/index.html`: TestNG's full report.
- `target/surefire-reports/emailable-report.html`: one-page summary.
- `target/screenshots/`: screenshots of failed browser tests.
- CI keeps all of these as artifacts on each run.

## Documentation

| Guide | What's in it |
|-------|--------------|
| [Learning roadmap](docs/LEARNING-ROADMAP.md) | 37 steps from installation to CI, with the file and command for each |
| [Interview preparation](docs/INTERVIEW-PREP.md) | Beginner to advanced questions with answers for 15 topics, scenarios |
| [Framework design](docs/FRAMEWORK-DESIGN.md) | Why each piece exists, when not to use it, trade-offs |
| [Setup and troubleshooting](docs/SETUP-AND-TROUBLESHOOTING.md) | Install, IDEs (IntelliJ, Eclipse, VS Code), Docker, CI, common errors |
| [Modernization report](docs/MODERNIZATION-REPORT.md) | What changed in December 2026 and why, validation results, risks |
| [Live practice sites](docs/LIVE-SITES.md) | Which public page each example opens, how CI runs them, what changed in December 2026 |
| [More ways: laptop examples](docs/LAPTOP-EXAMPLES.md) | Earlier laptop examples kept as a second approach next to the modernized ones |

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
[modernization report](docs/MODERNIZATION-REPORT.md#future-improvements).

## Contributing and security

See [CONTRIBUTING.md](CONTRIBUTING.md) and [SECURITY.md](SECURITY.md).
