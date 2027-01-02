# Architecture

How the parts of this repository fit together, what happens when one test runs, and what CI does
with every change. The same three diagrams are in each of these learning repositories, so you can
compare them. Words you do not know are in the [glossary](learning/glossary.md). The design
decisions behind it are in [framework-design.md](framework-design.md).

## 1. The parts

Arrows show who uses whom. `src/main` holds the small framework; `src/test` holds the tests.

```mermaid
flowchart TB
  MVN["./mvnw test -Dsuite=..."] --> SF[Maven Surefire] --> SUITES[suites/*.xml<br/>one per topic]
  SUITES --> TNG[TestNG]
  subgraph Tests[src/test/java: one package per topic]
    CR[cricket: worked example]
    BA[basics: annotations, groups,<br/>data, listeners, retries]
    TD[testdesign, interview, database]
    SEL[selenium, browser, challenges,<br/>reporting, grid]
  end
  TNG --> CR & BA & TD & SEL
  CR & BA --> DATA[src/test/resources/testdata<br/>CSV and Excel]
  SEL --> BT[support/BaseTest<br/>a browser per test]
  BT --> LIS[ScreenshotOnFailureListener]
  SEL --> PO[framework/pages<br/>page objects]
  BT --> DF[framework/DriverFactory<br/>ThreadLocal driver]
  DF --> SET[config/Settings<br/>BROWSER, HEADLESS, GRID_URL]
  DF --> B[Chrome, Firefox or Edge<br/>via Selenium Manager]
  DF --> G[(Selenium Grid in Docker<br/>or a cloud provider)]
  SEL --> SITE{support/Site<br/>PRACTICE_SITE}
  SITE -->|live| LIVE[Public practice sites]
  SITE -->|local| COPY[src/test/resources/site<br/>served by LocalSite]
```

Three decisions hold it together:

- **Suites decide what runs.** Every topic has its own file in `suites/`, and `./mvnw test` runs
  `suites/offline.xml`. A class that no suite lists never runs, which keeps each lesson separate.
- **Offline first.** Everything in chapter 1 and the worked example runs without a browser or the
  internet, in seconds. Browser tests run on the live practice sites, or on their local copies.
- **One browser per test and per thread.** `BaseTest` starts a fresh browser before every test and
  always closes it; `DriverFactory` keeps it in a `ThreadLocal`, which makes parallel runs safe.

## 2. What happens when one test runs

The worked example's `firstBallIsAFour`, from the command to the report.

```mermaid
sequenceDiagram
  autonumber
  participant M as Maven Surefire
  participant N as TestNG
  participant L as LoggingTestListener
  participant T as InningsTest
  participant I as Innings
  M->>N: run suites/cricket-worked-example.xml
  N->>N: test block "Smoke": include group smoke
  N->>T: @BeforeMethod newMatch() (alwaysRun)
  T->>I: Innings.chennaiAfter32Overs()
  N->>T: @Test startOfOver33()
  N->>L: onTestSuccess
  N->>T: @BeforeMethod newMatch()
  N->>T: @Test firstBallIsAFour() (dependsOnMethods startOfOver33)
  T->>I: ball(4)
  I-->>T: score "CHE 186/3", striker Rohan Iyer 68 off 59
  T->>T: assertThat(...) pass or fail
  alt the assert failed
    N->>L: onTestFailure
    N->>N: skip the tests that depend on it
  else it passed
    N->>L: onTestSuccess
  end
  N->>M: results
  M->>M: write target/surefire-reports
```

## 3. What CI does with every change

[`.github/workflows`](../.github/workflows) runs on every pull request and every push to `main`.

```mermaid
flowchart LR
  PR[Pull request or push] --> BUILD
  PR --> DOCS[Docs check<br/>links, Markdown, diagrams,<br/>workflow files]
  PR --> SEC[Security<br/>CodeQL, secrets in new commits,<br/>new dependencies]
  subgraph BUILD[Build and test: build.yml]
    OFF[Offline suite<br/>Ubuntu and Windows, Java 21 and 25]
    TOP[Each topic suite on its own<br/>cricket-worked-example.xml too]
    AL[Allure report]
    BR[Browser suite<br/>Chrome and Firefox, local copies]
    GR[Grid suite<br/>Selenium Grid in Docker]
  end
  OFF & AL & BR & GR --> SUM[Test summary on the run page]
  BUILD --> ART[Reports, screenshots,<br/>Allure report as artifacts]
  WEEK[Weekly, Monday] --> LIVE[Live sites and cloud<br/>live-sites.yml, not blocking]
  SUN[Weekly, Sunday] --> BC[Branch clean-up]
  DB[Dependabot, weekly] --> PR
```

- **Blocking checks** must be green before a pull request is merged: every job in `build.yml`, the
  docs check and security.
- **Not blocking:** `live-sites.yml`, which runs the browser examples on the public practice sites
  and the cloud tests. Those sites can be down or changed for reasons that have nothing to do with
  this code. It also runs on pull requests that change tests, so a changed site shows up early.
- Two suites fail on purpose (`always-run-enabled.xml` and `learning-failures.xml`). Their CI step
  checks that exactly the expected number of tests fail.
- Every run shows a short test summary (passed, failed, skipped) on its page, and keeps the reports
  as artifacts.

## See also

- [Learning order](learning/README.md) and [start here](learning/start-here.md)
- [Enhancement plan](enhancement-plan.md): what to improve next
- [Framework design](framework-design.md): why the framework is built this way
