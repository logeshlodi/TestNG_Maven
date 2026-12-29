# Allure reports

**What:** Allure turns test results into an HTML report that people outside the QA team can read:
a dashboard, a tree of features and stories, each test's steps, screenshots and attachments, and
trends between runs. TestNG's own report shows pass and fail; Allure shows *what the test did*.

**Why:** It is the report most Java automation teams use, and interviewers expect you to have set it up.
It helps you find the cause of a failure without rerunning the test, and it gives managers a view by
feature and severity.

**How it works here:**

1. `pom.xml` adds `allure-testng`. Its listener registers itself through Java's ServiceLoader, so
   every TestNG run writes JSON files to `target/allure-results` (set with the
   `allure.results.directory` system property in the Surefire configuration).
2. Surefire starts the AspectJ weaver as a Java agent. The agent is what records `@Step` and
   `@Attachment` methods. Without it the tests still pass, but those steps don't appear in the report.
3. The Allure command line reads `target/allure-results` and builds the HTML report.

| File | What it shows |
| --- | --- |
| `reporting/AllureReportTest` | `@Epic`, `@Feature`, `@Story`, `@Severity`, `@Owner`, `@Description`, `@Link`, lambda steps, `Allure.parameter`, data provider rows as parameters |
| `reporting/PaymentSteps` | `@Step` methods with `{parameter}` names, `@Attachment` returning JSON |
| `reporting/AllureEnvironmentListener` | writes `environment.properties` and copies `categories.json` into the results |
| `reporting/AllureBrowserTest` | each user action as a step, a screenshot and the page HTML attached (in `suites/browser.xml`) |
| `src/test/resources/allure/categories.json` | rules that sort failures into "Product defects", "Test defects" and so on |
| `suites/allure.xml` | the offline suite for this lesson |
| `.github/scripts/allure-check.py` | the CI check that the results have labels, steps and attachments |

## Run it

```bash
./mvnw test -Dsuite=suites/allure.xml          # writes target/allure-results
```

Then build the report with the Allure command line (it needs Java):

- macOS: `brew install allure`; Windows: `scoop install allure`; or download
  `allure-commandline-2.46.2.zip` from Maven Central
  (`https://repo1.maven.org/maven2/io/qameta/allure/allure-commandline/2.46.2/`) and unzip it.
- `allure serve target/allure-results` opens the report in your browser.
- `allure generate target/allure-results -o target/allure-report --clean` writes it to a folder.

`allure serve` starts a small web server because the report doesn't work when opened from a file.
In CI, the **Allure report** job runs the suite, checks the results and uploads both folders as the
`allure-report` artifact. Download it, unzip it and run `allure open allure-report`.

Try it: change an expected fee in `AllureReportTest.fees()` and run again. The failed test shows the
step where it failed, the receipt attachment and the AssertJ message, and `categories.json` puts it
under "Product defects".

## Interview questions

**Beginner**
- *What is Allure?* An open-source test report framework. Adapters for TestNG, JUnit, Cucumber,
  Playwright and others write results as JSON; the Allure command line turns them into an HTML
  report. (`reporting/AllureReportTest`)
- *Where do the results go, and what builds the report?* The listener writes `allure-results` (one
  `*-result.json` per test, plus attachments and containers). `allure generate` or `allure serve`
  builds the HTML from them.
- *How does Allure hook into TestNG?* Through the `AllureTestNg` listener, which registers itself
  through ServiceLoader. You can also list it in a suite's `<listeners>`.
- *What do `@Epic`, `@Feature` and `@Story` do?* They build the Behaviors tab: epic, then feature,
  then story. Use them to show coverage by business area.

**Intermediate**
- *Two ways to write steps?* A method marked `@Step("Pay {amount}")` (`PaymentSteps`), or
  `Allure.step("name", () -> ...)` inside the test. Lambdas need no agent; annotations need AspectJ.
- *Why the AspectJ agent?* `@Step` and `@Attachment` work by weaving code around the method calls.
  Without `-javaagent:aspectjweaver.jar` in Surefire's `argLine` the report has no steps.
- *How do you attach a screenshot?* Take it as bytes and call
  `Allure.attachment(name, "image/png", stream, AttachmentOptions.withFileExtension(".png"))`, or
  return `byte[]` from an `@Attachment(type = "image/png")` method. Do it in a listener's
  `onTestFailure` so every failed browser test gets one. (`reporting/AllureBrowserTest`)
- *Failed vs broken?* Failed: an assertion did not hold (`AssertionError`). Broken: any other
  exception, such as `NoSuchElementException` or a timeout. Broken usually points at the test or the
  environment, failed at the product.
- *What is `environment.properties`?* Key-value pairs shown on the overview: browser, environment,
  build. (`reporting/AllureEnvironmentListener`)
- *What is `categories.json`?* Rules that group failures by status and message or stack-trace
  pattern, such as "Timeouts and waits", so triage is faster.

**Advanced**
- *How do you keep history and trends between CI runs?* Copy the `history` folder from the previous
  report into the new `allure-results` before `allure generate`. CI does not do this by itself: store
  the last report (an artifact, a branch such as `gh-pages`, or a server like Allure TestOps).
- *How do parameters and retries show up?* Data provider rows become parameters of one test, so you
  see one entry with several runs. Allure groups reruns with the same history id as retries of one
  test instead of separate failures.
- *Parallel runs with Allure?* The lifecycle is thread-safe and keeps the current test per thread.
  Steps from different threads don't mix, as long as each test's driver is also per thread.
- *Links to Jira or a test-management tool?* `@Issue("PAY-12")` and `@TmsLink("TC-7")` with
  `allure.link.issue.pattern` and `allure.link.tms.pattern` in `allure.properties`; the report turns
  the id into a link.
- *Allure vs ExtentReports?* Both build HTML reports. Allure's results are files, so any language and
  framework can feed one report and CI only needs the command line; Extent is a Java library you call
  from code. Allure has the Behaviors tree, categories and retries built in.

**Common mistakes:** no AspectJ agent (no steps); keeping old results so the report mixes runs
(clean `target` or use `--clean`); opening `index.html` from disk instead of `allure open`;
attaching a screenshot on every step, which makes reports huge.

### Official documentation

- [Allure Report: TestNG](https://allurereport.org/docs/testng/)
- [Allure Report: install the command line](https://allurereport.org/docs/install/)
- [AspectJ weaver](https://eclipse.dev/aspectj/)
