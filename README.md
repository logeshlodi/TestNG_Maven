# TestNG_Maven

[![Build and test](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml/badge.svg)](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml)

A learning repository for **TestNG** and **Selenium WebDriver** with **Maven**: annotations, priorities,
groups, data providers, listeners, retries, parallel runs, Selenium basics, Grid and cloud runs.

> The repo is being modernized in steps. Step 1 brought the build up to date and took every secret
> out of the code. Step 2 (this version) turns every example into a runnable test against a practice
> site that starts inside the tests, adds a small framework (driver factory, page objects) and runs
> everything in CI, including on a Selenium Grid in Docker. Step 3 adds the learning roadmap and
> interview preparation.

## Requirements

| Tool | Version |
|------|---------|
| Java | 21 or newer (21 is the current LTS) |
| Maven | 3.9 or newer, or use the included wrapper `./mvnw` |
| Browser | Chrome or Firefox for the Selenium examples. Selenium Manager downloads the matching driver by itself. |

## Run it

```bash
cd TestNG_Maven
./mvnw test                                                   # offline TestNG basics, no browser
./mvnw test -Dsuite="TestNG XML Folder/browser.xml"          # every browser example (Chrome)
./mvnw test -Dsuite="TestNG XML Folder/TestNG_Priority.xml"  # one topic
./mvnw test -Dtest=DropDownExamples                          # one class
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

| Suite | What it runs | Needs |
|-------|--------------|-------|
| `offline.xml` (default) | Annotations, priority, groups, dependencies, assertions, retries, Excel data, JDBC with H2 | Nothing |
| `browser.xml` | All Selenium examples, data providers and parallel runs with a browser, challenges, page objects | Chrome (or `BROWSER=firefox` / `edge`) |
| `firefox.xml` | Firefox profile download | Firefox |
| `grid.xml` | Remote runs, downloads from a Grid node, which node ran the session | A Grid: `docker compose up -d`, then `GRID_URL=http://localhost:4444` |
| `live-sites.xml` | TestLeaf's public Leaftaps CRM | Internet |
| `cloud.xml` | Sauce Labs and BrowserStack | Accounts (see below) |
| `learning-failures.xml` | Tests that fail on purpose, to read failure reports | Nothing |
| `TestNG_*.xml`, `parallel.xml`, `sequential.xml` | One topic each | See the suite |

Browser settings, as environment variables or `-D` properties: `BROWSER` (chrome, firefox, edge),
`HEADLESS` (true or false; true by default on CI servers), `GRID_URL` (run on a Grid).

The browser examples use the practice pages in `src/test/resources/site`, served by `support.LocalSite`
inside the test run. Public demo sites change or vanish; local pages keep the examples working offline.

Reports are written to `TestNG_Maven/target/surefire-reports` (`index.html`, `emailable-report.html`).

## Secrets and accounts

No password or access key lives in this repo. Examples that need an account read it from an
environment variable, or from a `-D` system property with the same name, and skip themselves when it
isn't set. In CI, store them as repository secrets.

| Example | Settings |
|---------|----------|
| `gridScript.JqueryUi` (Sauce Labs) | `SAUCE_USERNAME`, `SAUCE_ACCESS_KEY` |
| `TestNG_Maven.UploadFiles` (BrowserStack) | `BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY` |
| `challenge.SampleTest`, `challenge.DownloadFiles2` (Selenium Grid) | `GRID_URL`, for example `http://localhost:4444` |
| `challenge.SendEmailReport` | `SMTP_USER`, `SMTP_PASSWORD`, `REPORT_MAIL_TO`, optional `SMTP_HOST`, `SMTP_PORT`, `REPORT_PATH` |
| `dataBaseTesting.DataBaseConnection` | `DB_URL`, `DB_USER`, `DB_PASSWORD` |

```bash
export SAUCE_USERNAME=your-sauce-username
export SAUCE_ACCESS_KEY=your-sauce-access-key
./mvnw test -Dsuite="TestNG XML Folder/cloud.xml"
```

All lookups go through `config.Settings`: environment variable first, then system property, then a
default.

## Start a local Selenium Grid

```bash
cd TestNG_Maven
docker compose up -d          # hub + Chrome node + Firefox node, UI at http://localhost:4444/ui
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite="TestNG XML Folder/grid.xml"
docker compose down
```

`docker-compose.yml` uses host networking so Grid browsers can reach the practice site. On Docker
Desktop (Windows, Mac) see the comment at the top of that file.
