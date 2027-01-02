# Chapter 2: Selenium with TestNG (roadmap steps 12 to 25)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner
- **You need first:** [Chapter 1](01-testng-basics.md), and Chrome or Firefox on your computer
- **By the end you can:** write a browser test that opens a page, finds elements, waits for them and
  checks the result, and explain how this repository runs it on a live site or a local copy

## The big picture

```mermaid
flowchart LR
  T[Test class<br/>extends BaseTest] -->|"@BeforeMethod"| DF[DriverFactory.start]
  DF --> SM[Selenium Manager<br/>finds the driver] --> B[Chrome or Firefox]
  T -->|"page(liveUrl, localCopy)"| S{PRACTICE_SITE}
  S -->|live| LIVE[Public practice site]
  S -->|local| COPY[Copy in src/test/resources/site]
  T --> F[Find an element: locator] --> W{Ready yet?<br/>wait}
  W -->|yes| A[Click, type, read] --> AS[Assert]
  T -->|"@AfterMethod"| Q[DriverFactory.quit]
```

## Idea: the first browser test (roadmap step 12)

### What it is

**Selenium WebDriver** is a library that lets Java code control a real browser: open a page, click,
type and read what is shown. A browser test is a TestNG test that uses it.

### Why we need it

Many bugs only show in the browser: a button that does nothing, a page that never finishes loading,
a form that loses what you typed. Only a test that uses the browser like a person can find them.

### Cricket comparison

Net practice against a bowling machine versus batting in a real match. The offline tests in
chapter 1 are the nets. A browser test walks out to the real pitch, with the real crowd and the
real light.

### In this repository

[`browser/FirstBrowserTest.java`](../../src/test/java/io/github/logeshlodi/testng/browser/FirstBrowserTest.java)
opens a page and checks its title. It extends
[`support/BaseTest.java`](../../src/test/java/io/github/logeshlodi/testng/support/BaseTest.java),
whose `@BeforeMethod` starts a fresh browser with `DriverFactory.start()` and whose `@AfterMethod`
closes it with `DriverFactory.quit()`, even when the test fails. Selenium Manager, part of Selenium,
finds the right browser driver by itself. Run
`./mvnw test -Dtest=FirstBrowserTest -DHEADLESS=false` and watch the browser open.

### Common mistake

Closing the browser only at the end of the test. If an assert fails first, the browser stays open
and the next test may fail too. Close it in an `@AfterMethod(alwaysRun = true)`, as `BaseTest` does.

## Idea: live practice sites and their local copies

### What it is

Every browser example opens a public practice page, such as the-internet.herokuapp.com. Each page
also has a small copy in `src/test/resources/site`, with the same ids and texts. `PRACTICE_SITE=local`
runs the same tests on the copies, with no internet.

### Why we need it

Public demo sites go down and change. A pull request should not fail because someone else's site
is having a bad day. The copies keep the quick checks repeatable; a weekly job still runs the live sites.

### Cricket comparison

Practising on the ground's own practice pitch before a match. It plays like the match pitch and
is always ready. The comparison stops here: the real match (the live site) can still surprise you,
which is why the live run still happens every week.

### In this repository

[`support/Site.java`](../../src/test/java/io/github/logeshlodi/testng/support/Site.java) chooses the
address with `page(liveUrl, localCopy)`, and
[`support/LocalSite.java`](../../src/test/java/io/github/logeshlodi/testng/support/LocalSite.java)
serves the copies during the run. Every page and its copy is listed in
[live-sites.md](../live-sites.md). Run `./mvnw test -Dtest=FirstBrowserTest -DPRACTICE_SITE=local`.

### Common mistake

Changing a locator in a test and not in the local copy. The live run passes and the pull request
check fails. When a live page changes, change its copy in `src/test/resources/site` too.

## Idea: locators (roadmap step 13)

### What it is

A **locator** tells Selenium how to find an element: `By.id`, `By.name`, `By.cssSelector`,
`By.xpath`, `By.linkText`.

### Why we need it

Selenium cannot click "the blue button on the right". It needs an exact way to find the same
element every time.

### Cricket comparison

Fielding positions. "Deep square leg" tells a fielder exactly where to stand. "Over there
somewhere" does not. A good locator is a named fielding position.

### In this repository

[`selenium/EditFieldsTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/EditFieldsTest.java)
finds fields by XPath from their heading, and
[`selenium/ButtonTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/ButtonTest.java)
reads a button's position and colour. Run `./mvnw test -Dtest=EditFieldsTest`.

Choose in this order: `id`, then `name`, then a short CSS selector, then XPath when you must match
text or move from one element to its neighbour.

### Common mistake

Copying the long XPath the browser offers, such as `/html/body/div[2]/div[1]/form/input[3]`. It
breaks as soon as anyone adds a `div`. Write a short locator that says what the element is.

## Idea: waits (roadmap step 16)

### What it is

A **wait** pauses the test until something is true: an element is visible, a text has changed, a
button can be clicked. An **explicit wait** (`WebDriverWait`) checks one condition again and again
until it is true or the time runs out. A **fluent wait** also lets you choose how often to check.

### Why we need it

Pages load in the background. A test that reads too early reads the old page and fails, though
nothing is broken. That is the most common cause of **flaky tests**.

### Cricket comparison

A fielder under a high catch watches the ball and closes their hands when it arrives.
`Thread.sleep` is closing your hands after two seconds, whatever the ball does. An explicit wait
watches the ball.

### In this repository

[`selenium/WaitTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/WaitTest.java)
has `explicitWait` and `fluentWait` on a page that shows "Hello World!" after a delay. Run
`./mvnw test -Dtest=WaitTest`.

### Common mistake

Fixing a flaky test with `Thread.sleep(3000)`. Every run gets 3 seconds slower and it still fails on
a slow day. Wait for the thing the test needs.

## Idea: drop-downs, alerts, frames and windows (roadmap steps 15 and 17 to 19)

### What it is

- A **drop-down** (`<select>`) is driven with Selenium's `Select` class: by visible text, value or index.
- An **alert** is a browser pop-up. `driver.switchTo().alert()` reads it, accepts it or dismisses it.
- A **frame** is a page inside a page. `driver.switchTo().frame(...)` moves into it.
- A new **window** or tab has a handle. `driver.switchTo().window(handle)` moves to it.

### Why we need it

Selenium talks to one place at a time. Until you switch, it cannot see what is inside a frame,
another tab or an alert.

### Cricket comparison

The third umpire's room. To watch a replay the umpire must leave the field and go into the room
(switch to the frame), then come back out (`defaultContent()`) to carry on the match. Nobody can
see both at once.

### In this repository

[`DropdownTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/DropdownTest.java),
[`AlertTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/AlertTest.java),
[`FrameTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/FrameTest.java) and
[`WindowTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/WindowTest.java), all in
`selenium/`. `FrameTest.findingWithoutSwitchingFails` is an `expectedExceptions` test: it proves that
an element inside a frame cannot be found without switching. Run `./mvnw test -Dtest=FrameTest`.

### Common mistake

Switching into a frame and forgetting to switch back. Every later locator looks inside the frame
and fails. End with `driver.switchTo().defaultContent()`.

## Idea: tables and files (roadmap steps 22, 24 and 25)

### What it is

- A **web table** is read row by row: find the rows, then the cells in each row.
- A **file upload** types the file's full path into the page's file box.
- A **download** is set up with browser options, so the file goes to a known folder the test can check.

### Why we need it

Reports, statements and scorecards are tables. Forms often ask for a document. Both are everyday
parts of real applications.

### Cricket comparison

The batting card is a table: find the row for Rohan Iyer, then the "R" column, to read his runs.
Uploading a file is handing the team sheet to the match referee before the toss.

### In this repository

[`selenium/WebTableTest.java`](../../src/test/java/io/github/logeshlodi/testng/selenium/WebTableTest.java),
[`challenges/MultipleFileUploadTest.java`](../../src/test/java/io/github/logeshlodi/testng/challenges/MultipleFileUploadTest.java)
and [`challenges/ChromeDownloadTest.java`](../../src/test/java/io/github/logeshlodi/testng/challenges/ChromeDownloadTest.java).
The sample files are in [`files/`](../../files). Run `./mvnw test -Dtest=WebTableTest`.

### Common mistake

Reading a cell by a fixed position such as "row 3, column 2". When a row is added, the test reads
the wrong cell. Find the row by its text first.

## Try it yourself

1. Run `./mvnw test -Dtest=WaitTest -DHEADLESS=false` and watch the page load before the check.
2. In `WaitTest.explicitWait`, change `Duration.ofSeconds(15)` to `Duration.ofMillis(100)` and read
   the `TimeoutException`. Put it back.
3. In `FirstBrowserTest`, change the expected title to `"The Internets"`, run it, and open the
   screenshot in `target/screenshots/`.

## Quiz

1. What does `BaseTest` do before and after every browser test?
   <details><summary>Answer</summary>Before: <code>DriverFactory.start()</code> opens a fresh browser. After: <code>DriverFactory.quit()</code> closes it, with <code>alwaysRun = true</code> so it closes even when the test fails.</details>
2. Why do the pull-request checks use `PRACTICE_SITE=local`?
   <details><summary>Answer</summary>So a public practice site that is down or changed cannot block a merge. The copies have the same ids and texts, and a weekly job still runs the live sites.</details>
3. Which locator should you try first?
   <details><summary>Answer</summary>An <code>id</code>: short, unique and not tied to the page's layout.</details>
4. Why is `Thread.sleep` a bad wait?
   <details><summary>Answer</summary>It always waits the full time, even when the page is ready, and still fails when the page is slower than the guess.</details>
5. You find an element in the page's HTML, but `findElement` says it does not exist. What do you check first?
   <details><summary>Answer</summary>Whether it is inside a frame (switch into it first), in another window or tab, or not loaded yet (wait for it).</details>

## Summary

- `BaseTest` gives every test its own browser and always closes it.
- `page(liveUrl, localCopy)` runs the same test on a live site or a local copy.
- Prefer ids; never copy long XPaths.
- Wait for a condition, never for a fixed time.
- Switch into frames, windows and alerts, and switch back.

## Next

[Chapter 3: data and framework](03-data-and-framework.md). Interview questions for these topics are
in sections 7 to 10 of [interview-prep.md](../interview-prep.md).
