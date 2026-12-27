# Framework design: the enterprise view

How the pieces in this repo fit together, and for each one why enterprises use it, when not to,
and what it costs.

```
TestNG_Maven/
├── src/main/java            reusable framework code (packages under io.github.logeshlodi.testng)
│   ├── config/Settings      environment variable → -D property → default
│   ├── framework/
│   │   ├── BrowserType      Chrome / Firefox / Edge options (Strategy)
│   │   ├── DriverFactory    one WebDriver per thread, local or Grid (Factory + ThreadLocal)
│   │   └── pages/           BasePage, LoginPage, DropdownPage (Page Object Model)
│   └── driver/              keyword-style wrapper (older style, kept for comparison)
├── src/test/java            lessons and tests, in learning order
│   └── support/             Site (live or local), LocalSite (web server for the copies), BaseTest, screenshot listener
├── src/test/resources       local copies of the live practice pages, Excel test data
├── suites/                  suites: offline, browser, grid, cloud, per topic
└── docker-compose.yml       Selenium Grid 4 with Chrome and Firefox nodes
```

A test asks `BaseTest` for a browser → `DriverFactory` reads `BROWSER`, `HEADLESS` and `GRID_URL`
through `Settings` → `BrowserType` builds the options → the driver is stored for the current thread →
the test drives page objects → a listener saves a screenshot if it fails → `@AfterMethod` quits.

## Configuration (`config.Settings`)

- **Why enterprises use it:** the same code runs on a laptop, in CI and against different
  environments; secrets come from the CI secret store.
- **When not to:** a one-off script. A single `System.getenv` is enough.
- **Advantages:** no secrets in git, no code change to switch browser or Grid.
- **Disadvantages:** settings are invisible in code; document them (README table).
- **Scalability:** add a properties file per environment (`env/qa.properties`) read after
  environment variables if the list grows.
- **Security:** environment variables can leak into logs; never print them. Rotate anything that was
  ever committed.

## Driver factory and ThreadLocal (`framework.DriverFactory`, `BrowserType`)

- **Why:** parallel runs need one browser per thread; choosing the browser by configuration keeps tests
  browser-agnostic.
- **When not to:** strictly sequential suites with a single browser can use a plain field in a base class.
- **Advantages:** safe parallelism, one place for timeouts, file detectors and Grid wiring.
- **Disadvantages:** ThreadLocal state is hidden; forgetting `quit()`/`remove()` leaks browsers in
  thread pools. TestNG's `timeOut` runs tests on another thread, which hides the driver from
  `@AfterMethod`.
- **Performance:** a fresh browser per test costs one to three seconds; isolation is usually worth it.
  Per-class browsers are faster but let state leak between tests.

## Page Object Model (`framework.pages`)

- **Why:** UI changes are fixed in one class; tests read as business steps; new team members learn
  the app from the page classes.
- **When not to:** throwaway scripts, or API-level tests.
- **Advantages:** less duplication, clearer tests, explicit waits in one place (`BasePage`).
- **Disadvantages:** more classes; "god pages" if a page object grows past one screen.
  Split large pages into components (header, search box).
- **Maintainability:** keep assertions in tests, not in page objects, so pages stay reusable.

## Keyword wrapper (`driver.GenericWrapper`)

- **Why it exists:** many teams start with one method per action that logs and screenshots every step.
- **When not to:** as the only layer in a large suite: tests become long lists of locators.
- **Lesson from the old version:** a static driver breaks parallel runs, and catching exceptions just to
  print them lets failed steps pass.

## Live practice sites and local copies (`support.Site`, `support.LocalSite`)

- **Default: live.** Each browser example opens the public practice page it was written for
  (`Site.page(liveUrl, localCopy)`), because the point is to drive a real site.
- **Local copies:** `PRACTICE_SITE=local` opens small copies of those pages served inside the test
  JVM. Pull-request checks use them: a check must fail only when the code under test is wrong, and
  public demo sites change and disappear (this repo lost five of them).
- **Both, always in step:** the copies mirror the live pages' ids and texts, and `live-sites.yml`
  runs every suite on the live sites on pull requests that change tests and every week, so a
  copy that drifts from its site shows up. In December 2026 the browser examples had run only on
  pages that existed nowhere else; see [live-sites.md](live-sites.md).
- **Enterprise equivalent:** dedicated test environments, service virtualisation (WireMock), and
  containers started per run (Testcontainers), plus a smoke run against the real environment.

## Assertions (AssertJ)

- **Why:** readable, chainable checks with good failure messages; TestNG 7.13 deprecated its own `Assert`.
- **Soft assertions:** use for forms and reports where you want every mismatch in one run. Not for steps
  that later steps depend on.

## Data-driven tests

- **Why:** one test, many cases; testers can add cases without code.
- **Trade-off:** Excel needs Apache POI and is hard to review in pull requests; prefer CSV or JSON for
  developer-owned data.
- **Security:** never put real accounts in test data.

## Listeners, retries and reporting

- **Why:** screenshots and logs on failure, reports for stakeholders, integration with dashboards.
- **Retries:** reduce noise from unstable environments, but track retried tests or flakiness hides.
- **Reports:** Surefire writes TestNG's HTML and JUnit XML; CI uploads them. Allure or ExtentReports add
  history and attachments if needed.

## Selenium Grid and cloud

- **Why:** parallel runs across browsers and machines; cloud adds real devices and old browser versions.
- **When not to:** small suites that finish quickly on one machine.
- **Scalability:** Grid scales by adding nodes (Docker, Kubernetes with KEDA autoscaling).
- **Security:** a Grid can open any URL its nodes reach; keep it on a private network. Cloud credentials
  belong in CI secrets.
- **Performance:** network latency per command; keep tests short and avoid chatty loops over elements.

## CI/CD

- **Why:** every change is tested the same way; reports and screenshots are kept.
- **Design here:** fast offline suite on every OS and Java version, browser suites on Linux, Grid in
  Docker, and live/cloud checks weekly so external outages don't block pull requests.
