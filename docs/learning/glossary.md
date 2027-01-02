# Glossary

Every word the chapters use that a beginner may not know, in plain English. Cricket comparisons
where they help.

| Word | What it means |
| --- | --- |
| **Alert** | A pop-up box from the browser (OK, or OK and Cancel). The page waits until someone answers it. |
| **Allure** | A report that shows each test's steps, screenshots and labels, like ball-by-ball commentary with replays. |
| **`alwaysRun`** | `alwaysRun = true` makes a method run even when what it depends on failed, or when a group filter would leave it out. |
| **Annotation** | A label that starts with `@` above a method, such as `@Test` or `@BeforeMethod`. It tells TestNG when to run the method. |
| **Arrange, act, assert** | The three parts of a test: set things up, do the action, check the result. |
| **Assertion (assert)** | The line that checks a result, such as `assertThat(innings.score()).isEqualTo("CHE 186/3")`. If it is wrong, the test fails. |
| **AssertJ** | A library of asserts that read like sentences: `assertThat(x).isEqualTo(y)`. |
| **Boundary value** | A value at the edge of a range, such as 0 balls or the last allowed amount. Most bugs live there. |
| **Browser driver** | A small program (chromedriver, geckodriver) that takes Selenium's commands and controls one browser. |
| **CI (continuous integration)** | A server that builds and tests the code on every change. Here it is GitHub Actions. |
| **Cloud provider** | A company that runs browsers for your tests on its machines, such as Sauce Labs or BrowserStack. |
| **CSS selector** | A short way to find elements by tag, id, class or attribute: `#finish`, `[name='q']`. |
| **CSV file** | A plain text table: one row per line, values separated by commas, such as `cricket-batters.csv`. |
| **Data-driven test** | One test method that runs once per row of data, like a bowling machine working through a list of deliveries. |
| **Data provider** | A method marked `@DataProvider` that returns the rows for a data-driven test. |
| **`dependsOnMethods`** | Runs a test only after the named test passed. If that one fails, this one is skipped. |
| **Docker** | A tool that starts programs in small, ready-made boxes called containers. Here it starts the Selenium Grid. |
| **Drop-down** | A list you pick one option from (`<select>` in HTML). Selenium's `Select` class drives it. |
| **Element** | One thing on a page: a button, a field, a heading, a table cell. |
| **Exception** | An error a program throws when something goes wrong, such as `IllegalArgumentException` for a bad value. |
| **Expected exception** | `expectedExceptions = ...` on a `@Test`: the test passes only if that error is thrown. |
| **Explicit wait** | A wait for one condition (`WebDriverWait`), checked again and again until it is true or time runs out. |
| **Factory (`@Factory`)** | Makes several objects of one test class, one per row of data, and runs every test on each. |
| **Flaky test** | A test that sometimes passes and sometimes fails with no change to the code. Usually a missing wait. |
| **Fluent wait** | An explicit wait where you also choose how often to check and which errors to ignore. |
| **Frame (iframe)** | A web page inside another web page. Selenium must switch into it first, like walking into the third umpire's room. |
| **GitHub Actions** | GitHub's CI service. Each workflow is a YAML file in `.github/workflows`. |
| **Grid (Selenium Grid)** | Machines that run browsers for tests: a hub sends each request to a free node. |
| **Group** | A name given to tests, such as `smoke` or `regression`, so a suite can run only some of them. Case-sensitive. |
| **H2** | A small database that can live only in memory while the tests run. |
| **Headless** | A browser running with no window on screen. Faster, and what CI uses. |
| **Hub and node** | In a Grid, the hub hands out the work and each node runs real browsers. |
| **Innings** | In cricket, one team's turn to bat. In the worked example, the `Innings` class keeps the score ball by ball. |
| **JDBC** | Java's standard way to connect to a database, run SQL and read the rows. |
| **Listener** | A class TestNG calls when a test starts, passes, fails or is skipped, like a scorer who records every ball. |
| **Local copy** | A copy of a practice page in `src/test/resources/site`, used with `PRACTICE_SITE=local`. |
| **Locator** | How Selenium finds an element: by id, name, CSS selector, XPath or link text. Like a named fielding position. |
| **Maven** | The build tool: downloads libraries and runs the tests. `./mvnw` is its wrapper. |
| **Over** | Six legal balls bowled by one bowler from one end. After each over the batters' ends swap. |
| **Page object** | A class for one page that holds its locators and actions, so tests never touch locators. |
| **Parallel run** | Running several tests at once, each on its own thread with its own browser, like several net lanes. |
| **Parameter (`@Parameters`)** | A value a test reads from the suite XML file, such as which browser to use. |
| **Priority** | `priority = 1` runs before `priority = 2`. Without it, tests run in alphabetical order of name. |
| **Record (Java)** | A short Java class that only holds values and cannot change, such as `Batter(name, runs, balls)`. |
| **Regression** | Something that used to work and is now broken. A regression suite is the full set of checks that catches them. |
| **Report** | The file a test run writes, such as `target/surefire-reports/index.html`: every test with its result. |
| **Retry analyzer** | A class that runs a failed test again a few times before it counts as failed, like a review. |
| **Secret** | A password or key kept out of the code, in environment variables locally and in repository secrets in CI. |
| **Selenium Manager** | The part of Selenium that finds or downloads the right browser driver by itself. |
| **Selenium WebDriver** | The library that lets Java code control a browser. |
| **Skipped test** | A test TestNG did not run, for example because the test it depends on failed. |
| **Smoke test** | A small set of the most important tests, run first to see if anything big is broken. |
| **Soft assert** | An assert that records a failure and carries on. `assertAll()` at the end reports every failure. |
| **Strike (on strike)** | The batter who faces the next ball. An odd number of runs, or the end of an over, changes who is on strike. |
| **Strike rate** | Runs scored per 100 balls faced: runs x 100 / balls, to one decimal place. 64 off 58 is 110.3. |
| **Suite file** | An XML file in `suites/` that lists which test classes run, in which groups, with which settings. |
| **Surefire** | The Maven plugin that runs the tests and writes reports to `target/surefire-reports`. |
| **Test case** | One check written down: what to do, and what should happen. |
| **Test data** | The values a test uses, such as the batters in `cricket-batters.csv`. Never real passwords. |
| **TestNG** | The Java test framework here: it finds `@Test` methods, runs them in order, groups or parallel, and writes the report. |
| **Thread** | A separate line of work inside one program. Parallel tests run on several threads at once. |
| **`ThreadLocal`** | A Java holder that keeps one value per thread, so each parallel test has its own browser. |
| **Wait** | A pause until something is true, such as an element being visible. Never a fixed `Thread.sleep`. |
| **Window handle** | The id of one browser tab or window, used to switch between them. |
| **Workflow** | One automated job list in GitHub Actions, such as `build.yml`. |
| **XPath** | A way to find elements by walking the page's tree, useful for "the field after the heading that says Email". |
