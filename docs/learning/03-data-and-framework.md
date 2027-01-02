# Chapter 3: data and framework (roadmap steps 26 to 33)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner to intermediate
- **You need first:** [Chapter 1](01-testng-basics.md) and [Chapter 2](02-selenium-with-testng.md)
- **By the end you can:** feed one test many rows of data, keep locators in page objects, and explain
  how this repository runs browser tests safely in parallel

## The big picture

```mermaid
flowchart TB
  subgraph Data[Where the data comes from]
    XML["Suite XML: @Parameters"]
    DP["Code: @DataProvider"]
    FILE[Files: CSV, Excel]
    DB[(H2 database)]
  end
  Data --> TEST[One test method, many runs]
  TEST --> PO[Page objects<br/>framework/pages]
  PO --> DF[DriverFactory<br/>one browser per thread]
  DF --> SET[Settings<br/>BROWSER, HEADLESS, GRID_URL]
  TEST --> PAR[Parallel runs<br/>parallel.xml, threadPoolSize]
```

## Idea: parameters from the suite file (roadmap step 26)

### What it is

`@Parameters({ "username", "browser" })` reads values from `<parameter>` lines in the suite XML. The
same test can then run with different values in different `<test>` blocks.

### Why we need it

The values that change between runs (which browser, which environment) belong in the run's
settings, not in the test code.

### Cricket comparison

The pitch report before the toss. The same team plays every match, but the report (green pitch,
dry pitch) changes how they play today. The suite file is the pitch report.

### In this repository

[`basics/ParametersTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/ParametersTest.java)
and [`suites/parameters.xml`](../../suites/parameters.xml), which runs the same test once in Chrome
and once in Firefox. `@Optional` gives a default when the suite sets no value. Run
`./mvnw test -Dsuite=suites/parameters.xml`.

### Common mistake

Running the class on its own with `-Dtest=ParametersTest` and wondering why it never uses Firefox.
Parameters come from the suite file. Without one, only the `@Optional` defaults are there, and a
parameter with no `@Optional` stops the test with an error.

## Idea: data providers (roadmap step 27)

### What it is

A **data provider** is a method marked `@DataProvider` that returns rows of values. A test that
names it with `dataProvider = "..."` runs once per row. The rows can come from code, a CSV file or an
Excel sheet.

### Why we need it

Ten logins to check should not mean ten copies of the same test. One test plus ten rows is easier
to read, and a new case is a new row.

### Cricket comparison

A bowling machine loaded with a list of deliveries: the same batter, the same shot practice, a new
ball each time. The test is the batter; the data provider is the list.

### In this repository

- [`basics/DataProviderTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/DataProviderTest.java):
  rows in code, with `parallel = true` and `indices` to run only some rows. Run
  `./mvnw test -Dsuite=suites/data-provider.xml`.
- [`basics/ExcelDataProviderTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/ExcelDataProviderTest.java):
  rows from `src/test/resources/testdata/logins.xlsx`, read with Apache POI.
- [`basics/TestDataProviders.java`](../../src/test/java/io/github/logeshlodi/testng/basics/TestDataProviders.java):
  providers kept in their own class and shared with `dataProviderClass`.
- The worked example's `StrikeRateTest` reads `cricket-batters.csv`
  ([step 1](worked-example-cricket.md#step-1-many-batters-one-test-a-data-provider-and-a-csv-file)).

### Common mistake

Putting the expected result in the code and only the input in the data. Then a new row needs a code
change too. Keep the input and the expected result on the same row, as the cricket CSV file does.

## Idea: factories (in suites/testng-features.xml)

### What it is

`@Factory` makes several objects of one test class, one per row of data, and runs every test
method on each. A data provider feeds one method; a factory feeds a whole class.

### Why we need it

When a group of checks must repeat for each screen size, country or user role, a factory runs the
whole group for each one without copying the class.

### Cricket comparison

The same fitness tests for every player in the squad. A factory makes one "player" object per name
and runs every test (sprint, catch, throw) on each of them.

### In this repository

[`basics/FactoryTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/FactoryTest.java)
builds one object per screen type, and
[`basics/FactoryMethodTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/FactoryMethodTest.java)
shows a factory method that builds them itself. Run `./mvnw test -Dsuite=suites/testng-features.xml`.

### Common mistake

Using a factory when a data provider would do. If only one test method needs the rows, a data
provider is simpler.

## Idea: database checks with JDBC (roadmap step 28)

### What it is

**JDBC** is Java's standard way to talk to a database: connect, run SQL, read the rows. An
**in-memory database** (H2 here) lives only while the test runs.

### Why we need it

What the screen shows is not always what was saved. A database check proves the record is really
there, with the right values.

### Cricket comparison

The official scorebook in the scorers' box. The big screen might show the wrong score for a moment,
but the scorebook is the record that counts. A database check reads the scorebook.

### In this repository

[`database/InMemoryDatabaseTest.java`](../../src/test/java/io/github/logeshlodi/testng/database/InMemoryDatabaseTest.java)
creates a table in `@BeforeClass`, then checks a row, and shows how a prepared statement blocks SQL
injection. Run `./mvnw test -Dtest=InMemoryDatabaseTest`.

### Common mistake

Testing against a shared database that other people also change. The test passes today and fails
tomorrow for no reason in your code. Use a fresh database for each run.

## Idea: page objects (roadmap steps 29 and 30)

### What it is

A **page object** is a class for one page. It holds that page's locators and offers actions in plain
words, such as `signInAs(username, password)`. Tests call the actions and never touch a locator.

### Why we need it

When a page changes, you fix one page object, not fifty tests. Tests also read like the steps a
person would take.

### Cricket comparison

The captain's field plan. Bowlers do not place each fielder themselves; they say "field for the
yorker" and the plan sets everyone. The test says "sign in"; the page object knows where each field is.

### In this repository

[`framework/pages/LoginPage.java`](../../src/main/java/io/github/logeshlodi/testng/framework/pages/LoginPage.java)
and [`BasePage.java`](../../src/main/java/io/github/logeshlodi/testng/framework/pages/BasePage.java),
used by [`selenium/PageObjectTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/PageObjectTest.java).
Each action returns a page, so steps can be chained. The older keyword style is in
[`driver/GenericWrapper.java`](../../src/main/java/io/github/logeshlodi/testng/driver/GenericWrapper.java).
Run `./mvnw test -Dtest=PageObjectTest`.

### Common mistake

Putting asserts inside the page object. Then the page decides what "correct" means for every test.
Let the page object return values, and let the test assert.

## Idea: driver factory, settings and parallel runs (roadmap steps 31 and 32)

### What it is

- [`DriverFactory`](../../src/main/java/io/github/logeshlodi/testng/framework/DriverFactory.java)
  starts the browser the run asks for: Chrome, Firefox or Edge, local or on a Grid.
- [`Settings`](../../src/main/java/io/github/logeshlodi/testng/config/Settings.java) reads
  `BROWSER`, `HEADLESS` and `GRID_URL` from environment variables or `-D` properties.
- A **parallel run** runs several tests at once, each on its own **thread**, a separate line of work
  inside the same program.

### Why we need it

A hundred browser tests one after another can take an hour. Four at a time take a quarter of that.
But two tests must never share one browser, or they click on each other's pages.

### Cricket comparison

Net sessions with several lanes. Four batters practise at once, each in their own lane with their
own bowler. `ThreadLocal` in `DriverFactory` is the netting between the lanes: every thread gets its
own browser.

### In this repository

`DriverFactory` keeps the browser in a `ThreadLocal<WebDriver>`.
[`suites/parallel.xml`](../../suites/parallel.xml) runs four classes with `parallel="classes"`, and
[`suites/sequential.xml`](../../suites/sequential.xml) runs the same four one after another.
[`basics/InvocationCountTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/InvocationCountTest.java)
repeats a test with `invocationCount`, and
[`basics/ThreadPoolSizeTimeoutTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/ThreadPoolSizeTimeoutTest.java)
adds `threadPoolSize` and `timeOut`. Run `./mvnw test -Dsuite=suites/parallel.xml`, then
`BROWSER=firefox ./mvnw test -Dtest=PageObjectTest`.

### Common mistake

A `static WebDriver driver` shared by all tests. In a parallel run two tests drive the same browser
and fail at random. Give each thread its own browser.

## Idea: test design techniques

### What it is

Ways to choose a small set of test cases that still finds the bugs: **equivalence partitions**
(one value from each group that behaves the same), **boundary values** (the edges of each group),
**decision tables**, **state transitions** and **pairwise** combinations.

### Why we need it

You can never test every possible value. These techniques tell you which few values matter most.

### Cricket comparison

Strike rate again: 0 off 0 balls, exactly a run a ball, and a negative score are the edges. The
worked example's `edgeCases` data provider tests exactly those instead of a thousand random scores.

### In this repository

The `testdesign` package, for example
[`testdesign/TransferLimitTest.java`](../../src/test/java/io/github/logeshlodi/testng/testdesign/TransferLimitTest.java),
explained in [test-design-techniques.md](../test-design-techniques.md). Run
`./mvnw test -Dsuite=suites/test-design.xml`.

### Common mistake

Testing many values from the middle of a range and none at its edges. Most bugs live at the
boundaries: 0, the limit, and one past the limit.

## Try it yourself

1. Add a sixth batter to `src/test/resources/testdata/cricket-batters.csv`: a made-up name, runs
   and balls, and the strike rate you work out by hand first. Run
   `./mvnw test -Dsuite=suites/cricket-worked-example.xml` and count the rows in the report.
2. In `DataProviderTest`, remove `indices = { 0, 2 }` and predict how many times `login` runs.
3. Run `./mvnw test -Dsuite=suites/sequential.xml` and then `suites/parallel.xml`, and compare the
   times in the output.

## Quiz

1. What is the difference between `@Parameters` and `@DataProvider`?
   <details><summary>Answer</summary><code>@Parameters</code> reads single values from the suite XML. <code>@DataProvider</code> is a method that returns many rows, and the test runs once per row.</details>
2. When would you use `@Factory` instead of a data provider?
   <details><summary>Answer</summary>When every test method in a class must run for each row, such as the same checks for each screen size.</details>
3. Why should tests not contain locators?
   <details><summary>Answer</summary>When the page changes, only its page object needs fixing, and tests read like a person's steps.</details>
4. What does `ThreadLocal` do in `DriverFactory`?
   <details><summary>Answer</summary>It gives each thread its own <code>WebDriver</code>, so tests running in parallel never share a browser.</details>
5. Which strike rate cases are boundary values?
   <details><summary>Answer</summary>0 off 0 balls (no division by zero), and a negative score (refused). A run a ball is a useful known value too.</details>

## Summary

- Suite parameters for settings, data providers for rows, factories for whole classes.
- Keep the input and the expected result on the same data row.
- Page objects hold locators; tests hold asserts.
- One browser per thread makes parallel runs safe.
- Test the edges: most bugs live at the boundaries.

## Next

[Chapter 4: Grid, cloud, CI and reports](04-grid-cloud-ci-reports.md). Interview questions for these
topics are in sections 4, 6, 11 and 14 of [interview-prep.md](../interview-prep.md).
