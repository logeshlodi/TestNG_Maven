# Chapter 4: Grid, cloud, CI and reports (roadmap steps 33 to 38)

## About this chapter

- **Read time:** 25 minutes
- **Level:** Intermediate
- **You need first:** [Chapter 3](03-data-and-framework.md). Docker for the Grid part (optional).
- **By the end you can:** run tests on a Selenium Grid, explain what CI does with every change, and
  read the TestNG and Allure reports

## The big picture

```mermaid
flowchart LR
  PR[Pull request] --> CI[GitHub Actions<br/>build.yml]
  CI --> OFF[Offline suite]
  CI --> TOP[Each topic suite on its own]
  CI --> BR[Browser suite<br/>local copies]
  CI --> GR[Tests on a Docker Grid]
  CI --> AL[Allure report]
  OFF & TOP & BR & GR --> REP[Reports and test summary]
  AL --> REP
  WEEK[Weekly] --> LIVE[live-sites.yml<br/>live sites and cloud]
```

## Idea: reports (roadmap step 33)

### What it is

After every run, TestNG and Maven Surefire write reports to `target/surefire-reports`:
`index.html` is the full report, and `emailable-report.html` is one page you can send to someone.

### Why we need it

A run with 120 tests is useless if nobody can see quickly what failed and why. The report is
where that answer lives.

### Cricket comparison

The scorecard after the match. It shows every batter's runs and how each one got out. A test report
shows every test's result and, for a failure, the message that says why.

### In this repository

Run any suite, for example `./mvnw test -Dsuite=suites/cricket-worked-example.xml`, and open
`target/surefire-reports/index.html`. Failed browser tests also leave a screenshot in
`target/screenshots/`, taken by
[`support/ScreenshotOnFailureListener.java`](../../src/test/java/io/github/logeshlodi/testng/support/ScreenshotOnFailureListener.java).
[`challenges/SendEmailReportExample.java`](../../src/test/java/io/github/logeshlodi/testng/challenges/SendEmailReportExample.java)
mails the one-page report, with the account from environment variables, never from the code.

### Common mistake

Reading only "BUILD FAILURE" in the terminal. Scroll up to "Tests run", then open the report: the
failure message usually says exactly what was wrong.

## Idea: Allure reports (roadmap step 38)

### What it is

**Allure** is a richer report. Tests can add **steps** (what the test did, in order), **attachments**
(a screenshot, the page's HTML) and **labels** (feature, severity) that sort the tests into a tree.

### Why we need it

A plain report says "failed". An Allure report shows which step failed, with the screenshot next to it.

### Cricket comparison

Ball-by-ball commentary with replays, instead of only the final score. You see every step of the
innings and can watch the moment it went wrong.

### In this repository

[`reporting/AllureReportTest.java`](../../src/test/java/io/github/logeshlodi/testng/reporting/AllureReportTest.java)
and [`reporting/AllureBrowserTest.java`](../../src/test/java/io/github/logeshlodi/testng/reporting/AllureBrowserTest.java),
explained in [allure-reports.md](../allure-reports.md). Run `./mvnw test -Dsuite=suites/allure.xml`,
then `allure serve target/allure-results` if you have the Allure command line.

### Common mistake

Attaching a screenshot to every step of every test. The report becomes slow and huge. Attach what
helps someone understand a failure.

## Idea: Selenium Grid in Docker (roadmap step 34)

### What it is

A **Selenium Grid** is a set of machines that run browsers for your tests. A **hub** takes each
request and sends it to a free **node** (a machine with Chrome or Firefox). **Docker** starts the hub
and nodes as small containers on your computer.

### Why we need it

One laptop can run only a few browsers at once. A Grid runs many, on many machines, and lets you
test browsers your laptop does not have.

### Cricket comparison

The ground staff at a stadium with several pitches. The head groundsman (the hub) sends each team
(a test) to a pitch that is free (a node). Teams do not pick the pitch themselves.

### In this repository

[`docker-compose.yml`](../../docker-compose.yml) starts a hub, a Chrome node and a Firefox node.
`DriverFactory` uses the Grid whenever `GRID_URL` is set.
[`grid/GridLinkCountTest.java`](../../src/test/java/io/github/logeshlodi/testng/grid/GridLinkCountTest.java)
and the other classes in [`suites/grid.xml`](../../suites/grid.xml) run there:

```bash
docker compose up -d
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml
docker compose down
```

### Common mistake

Starting the tests before the Grid is ready. The first tests fail with "could not start a new
session". CI waits until `http://localhost:4444/status` says ready; do the same.

## Idea: cloud runs (roadmap step 35)

### What it is

A **cloud provider** (Sauce Labs, BrowserStack) is a Grid someone else runs, with hundreds of
browser and system versions. You need your own account and its access key.

### Why we need it

Testing on many browser versions and phones without buying or looking after the machines.

### Cricket comparison

Hiring a fully equipped stadium for a day instead of building your own. You pay to use it and bring
your own team (your tests).

### In this repository

[`grid/SauceLabsFrameTest.java`](../../src/test/java/io/github/logeshlodi/testng/grid/SauceLabsFrameTest.java)
and [`browser/FileUploadTest.java`](../../src/test/java/io/github/logeshlodi/testng/browser/FileUploadTest.java)
read `SAUCE_USERNAME`, `SAUCE_ACCESS_KEY`, `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` from
environment variables. Without them the tests skip themselves (`SkipException`). Run
`./mvnw test -Dsuite=suites/cloud.xml` with your own account.

### Common mistake

Writing the access key in the code "just to try it". Once it is pushed, it is in the history for
ever. Keep keys in environment variables locally and in repository secrets in CI.

## Idea: CI with GitHub Actions (roadmap step 36)

### What it is

**CI (continuous integration)** means a server builds the code and runs the tests on every change.
Here the server is **GitHub Actions**, and each **workflow** is a YAML file in `.github/workflows`.

### Why we need it

"It works on my laptop" is not enough. CI runs the same checks on a clean machine every time, so a
broken change is caught before it is merged.

### Cricket comparison

The match referee checking the ball and the bats before every match, not only when someone
complains. Every change gets the same inspection.

### In this repository

[`.github/workflows/build.yml`](../../.github/workflows/build.yml) runs the offline suite on Ubuntu
and Windows, every topic suite on its own (the cricket suite too), the browser suite in Chrome and
Firefox on the local copies, the Grid suite in Docker, and the Allure report. Each run's page shows
a short test summary. `docs.yml` checks the documentation, `security.yml` scans for secrets and
risky code, and `live-sites.yml` runs weekly on the live sites. The [architecture](../architecture.md)
page draws all of it.

### Common mistake

Marking a failing check "not required" to merge faster. Fix the test, or if it fails for a reason
outside the code (a live site is down), move it to a job that does not block, as `live-sites.yml` does.

## Try it yourself

1. Run `./mvnw test -Dsuite=suites/learning-failures.xml`, open `index.html`, and find the message
   of each failed test.
2. If you have Docker, start the Grid, open `http://localhost:4444/ui` and watch a session appear
   while `grid.xml` runs.
3. Open the latest run of "Build and test" in the repository's Actions tab and find the test summary.

## Quiz

1. Which report do you open for the full picture, and which one do you email?
   <details><summary>Answer</summary><code>index.html</code> for the full picture; <code>emailable-report.html</code> is one page to send.</details>
2. What do the hub and the nodes of a Grid do?
   <details><summary>Answer</summary>The hub takes each new session request and sends it to a free node; each node runs real browsers.</details>
3. How does `DriverFactory` know to use the Grid?
   <details><summary>Answer</summary><code>GRID_URL</code> is set, as an environment variable or a <code>-D</code> property.</details>
4. What happens to the cloud tests when no account is set?
   <details><summary>Answer</summary>They skip themselves with a <code>SkipException</code>, so the run stays green.</details>
5. Why does the live-sites workflow not block pull requests?
   <details><summary>Answer</summary>Public sites go down and change for reasons that have nothing to do with this code. The blocking checks run the same tests on local copies.</details>

## Summary

- Reports are in `target/surefire-reports`; screenshots of failures in `target/screenshots`.
- Allure adds steps, attachments and labels.
- A Grid's hub sends each test to a free node; `GRID_URL` turns it on.
- Cloud accounts come from environment variables and secrets, never from the code.
- CI runs every check on every change.

## Next

The [interview prep](../interview-prep.md), sections 12 and 13, and the
[framework design](../framework-design.md) notes.
