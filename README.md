# TestNG_Maven

[![Build and test](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml/badge.svg)](https://github.com/logeshlodi/TestNG_Maven/actions/workflows/build.yml)

A learning repository for **TestNG** and **Selenium WebDriver** with **Maven**: annotations, priorities,
groups, data providers, listeners, retries, parallel runs, Selenium basics, Grid and cloud runs.

> The repo is being modernized in steps. Step 1 (this version) brings the build up to date and takes
> every secret out of the code. Later steps move the examples into runnable tests with working demo
> sites, and add the full learning roadmap and interview preparation.

## Requirements

| Tool | Version |
|------|---------|
| Java | 21 or newer (21 is the current LTS) |
| Maven | 3.9 or newer, or use the included wrapper `./mvnw` |
| Browser | Chrome or Firefox for the Selenium examples. Selenium Manager downloads the matching driver by itself. |

## Run it

```bash
cd TestNG_Maven
./mvnw test                      # offline TestNG basics, no browser needed (this is what CI runs)
./mvnw test -Dsuite="TestNG XML Folder/TestNG_Priority.xml"   # any other suite
```

On Windows use `mvnw.cmd` instead of `./mvnw`.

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
./mvnw test -Dsuite="TestNG XML Folder/cloud-and-grid.xml"
```

All lookups go through `config.Settings`: environment variable first, then system property, then a
default.

## Start a local Selenium Grid

```bash
docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-chrome
export GRID_URL=http://localhost:4444
```
