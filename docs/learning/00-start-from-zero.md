# Chapter 0: start from zero

## About this chapter

- **Read time:** 20 minutes
- **Level:** Beginner, no testing or programming needed
- **You need first:** nothing. A computer with this repository on it helps, see [Setup](../setup-and-troubleshooting.md).
- **By the end you can:** explain what testing and TestNG are, and run your first suite

## The big picture

```mermaid
flowchart LR
  M[./mvnw test] --> SF[Maven Surefire]
  SF -->|reads| X[suites/offline.xml]
  X -->|lists the classes| T[TestNG]
  T -->|runs every @Test| C[Your test classes]
  C --> R{Pass or fail?}
  R --> REP[Report in<br/>target/surefire-reports]
```

You type one command. Maven builds the code and hands the suite file to TestNG. TestNG runs every
test method the suite names and writes a report that says which passed and which failed.

## Idea: software testing

### What it is

Testing means checking that software does what it should. You try it, you compare what happens
with what should happen, and you report any difference.

### Why we need it

Software is written by people, and people make mistakes. A bug found by a tester costs a little.
The same bug found by a customer costs money, time and trust.

### Cricket comparison

Think of the third umpire. The on-field umpire gives a decision, and the third umpire checks it
against the replay before it counts. A tester is the third umpire for software: nothing goes out
until someone has checked it against what should happen.

The comparison stops here: an umpire checks one decision, while a tester checks the same things
again and again, every time the software changes.

### In this repository

Every Java class ending in `Test` under `src/test/java` is one set of checks. Open
[`cricket/StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/StrikeRateTest.java):
it checks the strike rate of five batters against the scorecard.

### Common mistake

Believing that "no bugs found" means "no bugs". Testing shows that bugs are there. It can never
prove that none are left. Good testers choose their checks so that the important bugs are found first.

## Idea: manual and automated testing

### What it is

In manual testing a person tries the app and checks the results by eye. In automated testing a
program does the steps and the checks, and a person reads the result.

### Why we need it

A person gets tired and bored doing the same 200 checks before every release. A program runs them
in seconds, the same way every time, even at 3 AM.

### Cricket comparison

Ball-tracking (Hawk-Eye) follows every ball the same way, every time, all day. A commentator's eye
is better at noticing something new and odd. Teams use both, and so do testers: automation for the
repeated checks, people for exploring.

### In this repository

This whole repository is automated tests. `./mvnw test` runs the offline suite, more than 120
checks, in under a minute. The [worked example](worked-example-cricket.md) shows the same checks
worked out by hand first, then by a test.

### Common mistake

Automating everything. Automate the checks that repeat and matter. Explore the rest by hand.

## Idea: TestNG, a test framework

### What it is

TestNG is a free Java library that finds the methods marked `@Test`, runs them, and records which
passed, failed or were skipped. "NG" stands for "next generation".

### Why we need it

Without a framework you would write your own code to run each check, catch its errors, count the
results and print a report. TestNG does all of that, and adds what large test sets need: running
tests in a chosen order, in groups, with many rows of data, and several at once.

### Cricket comparison

The match referee and the scorers. The players play; the referee makes sure the match follows the
rules, and the scorers record every ball. TestNG does not play the game (your code does), but it
runs it by the rules and keeps the score.

### In this repository

[`basics/AnnotationOrderTest.java`](../../src/test/java/io/github/logeshlodi/testng/basics/AnnotationOrderTest.java)
has every TestNG annotation in one class. Run it and watch the order they print in:

```bash
./mvnw test -Dsuite=suites/annotation-order.xml
```

### Common mistake

Giving a test method a return value, such as `public int checkScore()`. TestNG leaves out `@Test`
methods that return something: they never run, and only a warning in the log says why. Write every test as `public void`.

## Idea: a test, a check and a report

### What it is

A test is a small piece of code with three parts: **arrange** (set things up), **act** (do the
thing) and **assert** (check the result). The report lists every test with a pass or a fail.

### Why we need it

Three clear parts make a test easy to read. A report lets anyone see in a minute what works and
what broke.

### Cricket comparison

A scorecard. Each ball is recorded the same way (bowler, batter, runs), so anyone can read the
match afterwards. A test report is the scorecard of a test run.

### In this repository

In [`cricket/InningsTest.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/InningsTest.java),
`firstBallIsAFour` arranges a match (in `@BeforeMethod`), acts (`innings.ball(4)`) and asserts
(`assertThat(innings.score()).isEqualTo("CHE 186/3")`). After any run, open
`target/surefire-reports/index.html` for the full report, or `emailable-report.html` for one page.

### Common mistake

A test with no assert. It runs code but checks nothing, so it passes even when the code is wrong.
Every test needs at least one `assertThat(...)`.

## Idea: Java, Maven and suite files

### What it is

- **Java** is the programming language the tests are written in.
- **Maven** builds the project: it downloads the libraries and runs the tests. `./mvnw` is a small
  script that downloads the right Maven for you.
- A **suite file** is an XML file in `suites/` that tells TestNG which classes to run, in which
  groups, with which settings. `./mvnw test` runs `suites/offline.xml`; `-Dsuite=` picks another.

### Why we need it

TestNG only runs tests. You still need a language to write them in, a tool to build and start
them, and a list that says which tests belong to this run.

### Cricket comparison

Java is the player's skill, Maven is the kit bag that brings everything to the ground, and the
suite file is the team sheet: it names who plays today and in which order they bat.

### In this repository

[`pom.xml`](../../pom.xml) lists every library and its version, and sets `suites/offline.xml` as the
default suite. [`suites/cricket-worked-example.xml`](../../suites/cricket-worked-example.xml) is a
short suite you can read in a minute.

### Common mistake

Adding a new test class and wondering why it never runs. With suite files, a class runs only when
a suite lists it. Add it to the right file in `suites/` (see [CONTRIBUTING.md](../../CONTRIBUTING.md)).

## Try it yourself

1. Run `./mvnw test` and find the line that says how many tests passed.
2. Open `target/surefire-reports/emailable-report.html` in a browser and find `firstBallIsAFour`.
3. In `InningsTest`, change `"CHE 186/3"` to `"CHE 185/3"`, run
   `./mvnw test -Dsuite=suites/cricket-worked-example.xml`, and read the failure message. Put it back.

## Quiz

1. What are the three parts of a test?
   <details><summary>Answer</summary>Arrange (set things up), act (do the thing), assert (check the result).</details>
2. What does TestNG do that plain Java does not?
   <details><summary>Answer</summary>It finds the <code>@Test</code> methods, runs them, catches their failures, and reports passed, failed and skipped tests. It also adds order, groups, data and parallel runs.</details>
3. Which suite does `./mvnw test` run, and how do you run another one?
   <details><summary>Answer</summary><code>suites/offline.xml</code>, set in <code>pom.xml</code>. Another one: <code>./mvnw test -Dsuite=suites/groups.xml</code>.</details>
4. Does "all tests passed" mean the software has no bugs?
   <details><summary>Answer</summary>No. It means the things the tests check work. Bugs can hide where no test looks.</details>

## Summary

- Testing compares what happens with what should happen.
- Automation repeats checks quickly and the same way every time.
- TestNG runs the `@Test` methods and keeps the score.
- A test arranges, acts and asserts.
- Suite files in `suites/` decide what runs; `./mvnw` builds and starts it all.

## Next

[Worked example: the cricket scorecard](worked-example-cricket.md), then
[Chapter 1: TestNG basics](01-testng-basics.md).
