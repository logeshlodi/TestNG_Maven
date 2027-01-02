# Chapter 1: TestNG basics (roadmap steps 1 to 11)

## About this chapter

- **Read time:** 30 minutes
- **Level:** Beginner
- **You need first:** [Chapter 0](00-start-from-zero.md) and the [worked example](worked-example-cricket.md)
- **By the end you can:** control the order tests run in, pick tests by group, check results with
  hard and soft asserts, and explain listeners and retries

## The big picture

```mermaid
flowchart TB
  SUITE["@BeforeSuite, @BeforeTest, @BeforeClass"] --> BM["@BeforeMethod"]
  BM --> T["@Test: priority, dependsOnMethods, groups"]
  T --> A{Asserts pass?}
  A -->|yes| P[Passed]
  A -->|no| F[Failed]
  F -->|retryAnalyzer| T
  T -->|expected exception thrown| P
  P & F --> L[Listeners hear every result]
  L --> AM["@AfterMethod, then @AfterClass, @AfterTest, @AfterSuite"]
```

## Idea: annotations and their order (roadmap step 3)

### What it is

An **annotation** is a label that starts with `@`, written above a method. It tells TestNG when to
run that method: `@BeforeSuite` once at the very start, `@BeforeMethod` before every test, `@Test` for
the test itself, and an `@After...` partner for each `@Before...`.

### Why we need it

Tests need things set up before they run and tidied away afterwards. Annotations put that work in
one place, so no test has to repeat it.

### Cricket comparison

A match day. The toss happens once (`@BeforeSuite`). Before every over the fielders take their
places (`@BeforeMethod`). The over itself is the `@Test`. After every over the umpires check the ball
(`@AfterMethod`), and the presentation happens once at the end (`@AfterSuite`).

### In this repository

[`basics/AnnotationOrderTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/AnnotationOrderTest.java)
uses every annotation and prints its name. Run `./mvnw test -Dsuite=suites/annotation-order.xml`
and read the order in the output. In the worked example,
[`InningsTest.newMatch()`](../../src/test/java/io/github/logeshlodi/testng/cricket/InningsTest.java)
is a `@BeforeMethod` that gives every test a fresh match.

### Common mistake

Putting set-up code in `@BeforeClass` and then changing it inside tests. Every test in the class
shares that one object, so the second test sees what the first one changed. Use `@BeforeMethod`
when each test needs a clean start.

## Idea: priority and the default order (roadmap step 4)

### What it is

`@Test(priority = 1)` runs before `priority = 2`. Without any priority, TestNG runs the tests of a
class in alphabetical order of their method names, not in the order you wrote them.

### Why we need it

Sometimes a flow must go in order: log in, choose a product, pay, sign out. Priority says so in the code.

### Cricket comparison

The batting order. The captain writes who goes in first, second and third. If nobody writes an
order, you get an order anyway (alphabetical here), and it is rarely the one you wanted.

### In this repository

[`PriorityTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/PriorityTest.java)
numbers its five steps, and
[`WithoutPriorityTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/WithoutPriorityTest.java)
has the same steps with no numbers. Run `./mvnw test -Dsuite=suites/priority.xml`, then
`./mvnw test -Dsuite=suites/without-priority.xml`, and compare the order.

### Common mistake

Using priority to pass data from one test to the next. If the first test fails, the next one still
runs and fails for a confusing reason. When a test truly needs another one first, use
`dependsOnMethods` (next idea).

## Idea: dependencies, `alwaysRun` and `enabled` (roadmap step 5)

### What it is

- `dependsOnMethods = "login"` runs a test only after `login` has passed. If `login` fails, the test
  is **skipped**, not failed.
- `alwaysRun = true` runs the method even when what it depends on failed. Tidy-up methods use it.
- `enabled = false` switches a test off without deleting it.

### Why we need it

When the first step breaks, ten later failures all say the same thing and hide the real cause.
Skipping them points the report at the one test that matters.

### Cricket comparison

A run-out review. If the third umpire cannot see whether the bat was grounded, there is no point
checking the next frame for the bails. The later checks are skipped, because the first one decides everything.

### In this repository

[`DependsOnMethodsTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/DependsOnMethodsTest.java)
and [`AlwaysRunEnabledTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/AlwaysRunEnabledTest.java).
Run `./mvnw test -Dsuite=suites/depends-on-methods.xml`. In the worked example, `endOfOverSwapsStrike`
depends on `firstBallIsAFour` ([step 4](worked-example-cricket.md#step-4-skip-what-cannot-pass-dependsonmethods)).

### Common mistake

Letting a dependent test use data that the earlier test left behind. The dependency decides the
order and the skipping; each test should still build its own data.

## Idea: groups (roadmap step 6)

### What it is

A **group** is a name you give to tests, such as `smoke` or `regression`. A suite file can then run
only some groups (`<include>`) or leave some out (`<exclude>`).

### Why we need it

A quick set of checks runs on every change; the full set runs at night. Groups let one codebase
serve both without copying tests.

### Cricket comparison

The squad and the playing eleven. Everyone is in the squad (all tests). For today's match the
selectors pick eleven by role (a group). The rest stay in the squad for another day.

### In this repository

[`GroupsTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/GroupsTest.java) tags
its tests `Smoke`, `Sanity` and `Regression`, and
[`suites/groups.xml`](../../suites/groups.xml) includes `Sanity` and excludes `Regression`. Run
`./mvnw test -Dsuite=suites/groups.xml`. The worked example's suite runs `smoke` and then
`regression` ([step 3](worked-example-cricket.md#step-3-smoke-first-then-regression-groups-in-the-suite-file)).

### Common mistake

Forgetting that group names are case-sensitive. `Smoke` in `GroupsTest` and `smoke` in the cricket
tests are two different groups. A second mistake: a group filter also leaves out `@BeforeMethod`
methods that belong to no group, unless they say `alwaysRun = true`.

## Idea: hard and soft asserts (roadmap step 7)

### What it is

An **assert** checks one result. A **hard assert** stops the test at the first wrong value. A **soft
assert** writes the failure down and carries on, then reports every failure together at the end.
This repository mostly uses AssertJ's `assertThat(...)`, which reads like a sentence.

### Why we need it

Hard asserts are right when the next line makes no sense after a failure. Soft asserts are right
when you check many fields of one screen and want to see every wrong one in a single run.

### Cricket comparison

A hard assert is a wicket: the batter is out and the innings of that test ends. A soft assert is
the scorer noting every wide in the over and adding them up when the over is done.

### In this repository

[`AssertionTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/AssertionTest.java)
shows TestNG's `Assert` and `SoftAssert` and AssertJ's `assertThat` and `SoftAssertions`. Run
`./mvnw test -Dsuite=suites/assertion.xml`.

### Common mistake

Forgetting `softAssert.assertAll()` at the end. Without it the soft assert never reports, and a
test full of wrong values passes.

## Idea: expected exceptions (roadmap step 8)

### What it is

`@Test(expectedExceptions = IllegalArgumentException.class)` passes only if the test throws that
error. `expectedExceptionsMessageRegExp` also checks the error's message.

### Why we need it

Good code refuses bad input. A test must prove the refusal happens, not only that good input works.

### Cricket comparison

The umpire signalling a no-ball when the bowler oversteps. The test is "overstep and see the
signal". If the umpire stays silent, the test fails.

### In this repository

[`ExpectedExceptionsTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/ExpectedExceptionsTest.java),
run with `./mvnw test -Dsuite=suites/expected-exceptions.xml`, and the worked example's
`negativeRunsAreRefused` ([step 5](worked-example-cricket.md#step-5-a-wrong-ball-must-be-refused-expectedexceptions)).

### Common mistake

Expecting a very general error such as `Exception.class`. Then a typo that throws
`NullPointerException` also passes. Expect the exact error, and check its message.

## Idea: listeners and retries (roadmap steps 10 and 11)

### What it is

- A **listener** is a class TestNG calls when something happens: a test starts, passes, fails or is
  skipped. It can log, take a screenshot or write a report.
- A **retry analyzer** runs a failed test again, a set number of times, before it counts as failed.

### Why we need it

Listeners add behaviour to every test without touching any test. Retries help when a failure is
caused by something outside the code, such as a slow machine, and not by a bug.

### Cricket comparison

A listener is the scorer: they do not play, but they hear about every ball and write it down. A
retry is a review: the decision is looked at again before it is final. A team gets only a few
reviews, and so should a test.

### In this repository

- [`LoggingTestListener.java`](../../src/test/java/io/github/logeshlodi/testng/basics/LoggingTestListener.java)
  prints every result. The cricket suite and `offline.xml` both list it in `<listeners>`.
- [`support/ScreenshotOnFailureListener.java`](../../src/test/java/io/github/logeshlodi/testng/support/ScreenshotOnFailureListener.java)
  saves a screenshot when a browser test fails.
- [`RetryAnalyzer.java`](../../src/test/java/io/github/logeshlodi/testng/basics/RetryAnalyzer.java)
  retries up to twice, used by [`RerunFailedTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/RerunFailedTest.java).
  Run `./mvnw test -Dsuite=suites/rerun-failed-tests.xml`.

### Common mistake

Using retries to hide a real bug. A test that passes only on the second try is telling you
something. Keep the retry count low and read which tests needed one.

## Try it yourself

1. In `PriorityTest`, swap the priorities of `addToCart` and `donePayment`, predict the new order,
   then run `./mvnw test -Dsuite=suites/priority.xml`.
2. In `suites/groups.xml`, change `<include name="Sanity"/>` to `<include name="Smoke"/>` and count
   the tests that run.
3. In `InningsTest`, remove `alwaysRun = true` from `newMatch()` and run
   `./mvnw test -Dsuite=suites/cricket-worked-example.xml`. Read why the tests fail, then put it back.

## Quiz

1. Which runs first with no priorities: a method called `signout` or one called `addToCart`?
   <details><summary>Answer</summary><code>addToCart</code>. Without priorities TestNG runs a class's tests in alphabetical order of their names.</details>
2. What happens to a test when the method it depends on fails?
   <details><summary>Answer</summary>It is skipped, not failed, so the report points at the one real cause.</details>
3. What is the difference between a hard and a soft assert?
   <details><summary>Answer</summary>A hard assert stops the test at the first wrong value. A soft assert records every failure and reports them all at <code>assertAll()</code>.</details>
4. Why does `newMatch()` in `InningsTest` need `alwaysRun = true`?
   <details><summary>Answer</summary>The suite picks tests by group. A <code>@BeforeMethod</code> in no group is left out of a group run unless it says <code>alwaysRun = true</code>, and then <code>innings</code> would be empty.</details>
5. Name two things a listener can do.
   <details><summary>Answer</summary>Log each result, take a screenshot on failure, or write a report. It does them for every test without changing any test.</details>

## Summary

- `@Before...` and `@After...` methods wrap the tests; `@BeforeMethod` gives each test a clean start.
- Priority sets an order; `dependsOnMethods` skips what cannot pass.
- Groups pick which tests run today, and their names are case-sensitive.
- Check results with asserts, and prove that bad input is refused with `expectedExceptions`.
- Listeners watch every test; retries are reviews, so use few.

## Next

[Chapter 2: Selenium with TestNG](02-selenium-with-testng.md). Interview questions for these
topics are in sections 1 to 5 of [interview-prep.md](../interview-prep.md).
