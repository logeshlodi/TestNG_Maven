# Learning order

New here? Read [Start here](start-here.md) first: it tells you which steps to take and which to skip.

Every step has four parts, the same in each of these learning repositories:

- **Read:** the chapter or the test to read.
- **Run:** the command that shows it working. On Windows use `mvnw.cmd` instead of `./mvnw`.
- **Try:** a small change to make, then watch what happens.
- **Check:** questions to answer from memory, in the chapter's quiz and in [interview-prep.md](../interview-prep.md).

Words you do not know are in the [glossary](glossary.md). Commands you type often are in the
[cheat sheet](../cheat-sheet.md). How the parts fit together is in [architecture](../architecture.md).
The full list of 38 roadmap steps with every class is in the [learning roadmap](../learning-roadmap.md).

```mermaid
flowchart LR
  S0[0. Start from zero] --> WE[Worked example:<br/>cricket scorecard]
  WE --> S1[1. TestNG basics<br/>roadmap 1-11]
  S1 --> S2[2. Selenium with TestNG<br/>roadmap 12-25]
  S2 --> S3[3. Data and framework<br/>roadmap 26-33]
  S3 --> S4[4. Grid, cloud, CI, reports<br/>roadmap 34-38]
  S4 --> I[Interview prep]
```

In this repository a whole topic is usually one suite file: `./mvnw test -Dsuite=suites/<file>.xml`.
One class is `./mvnw test -Dtest=WaitTest`. Steps 0, WE and 1 need no browser.

| Step | Read | Run | Try | Check |
| --- | --- | --- | --- | --- |
| 0 | [Start from zero](00-start-from-zero.md) | `./mvnw test` | Change an expected value in `InningsTest` and read the failure | [Quiz](00-start-from-zero.md#quiz) |
| WE | [Worked example: cricket scorecard](worked-example-cricket.md) | `./mvnw test -Dsuite=suites/cricket-worked-example.xml` | The three "break it on purpose" changes | Explain each step to a friend |
| 1 | [TestNG basics](01-testng-basics.md): annotations, priority, dependencies, groups, asserts, exceptions, listeners, retries | `./mvnw test -Dsuite=suites/annotation-order.xml` | Remove a `priority` and predict the new order | [Quiz](01-testng-basics.md#quiz), [interview topics 1-5](../interview-prep.md) |
| 2 | [Selenium with TestNG](02-selenium-with-testng.md): first browser test, locators, waits, drop-downs, alerts, frames, windows, tables, files | `./mvnw test -Dsuite=suites/browser.xml -DPRACTICE_SITE=local` | Shorten a wait in `WaitTest` and read the timeout | [Quiz](02-selenium-with-testng.md#quiz), [interview topics 7-10](../interview-prep.md) |
| 3 | [Data and framework](03-data-and-framework.md): parameters, data providers, factories, JDBC, page objects, driver factory, parallel runs, test design | `./mvnw test -Dsuite=suites/testng-features.xml` | Add a row to a data provider | [Quiz](03-data-and-framework.md#quiz), [interview topics 4, 6, 11, 14](../interview-prep.md) |
| 4 | [Grid, cloud, CI and reports](04-grid-cloud-ci-reports.md): Docker Grid, cloud runs, GitHub Actions, Allure | `./mvnw test -Dsuite=suites/allure.xml` | Start the Grid with Docker and run `grid.xml` | [Quiz](04-grid-cloud-ci-reports.md#quiz), [interview topics 12-13](../interview-prep.md) |
| Next | [Framework design](../framework-design.md), [test design techniques](../test-design-techniques.md) | `./mvnw verify` | Write a new test class from memory and add it to a suite | [Interview prep](../interview-prep.md) |

At about an hour a day, steps 0 and 1 take a week, and the rest another two or three weeks. The
roadmap's own [suggested pace](../learning-roadmap.md#suggested-pace) gives one week per step.

## How to use a step

1. Read the chapter once, quickly. Then open the test it names and read it slowly: the Javadoc
   explains why, not just what.
2. Run the command and open `target/surefire-reports/index.html`. For browser tests, add
   `-DHEADLESS=false` and watch the browser.
3. Make the "Try" change and predict what will happen before you run it.
4. Answer the quiz out loud before you open the answers.
5. Break something on purpose and fix it. A test you have broken is a test you understand.

Each chapter follows the same [chapter template](chapter-template.md).
