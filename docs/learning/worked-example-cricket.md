# Worked example: the cricket scorecard

Your first real TestNG tests, one step at a time, on something you already know how to read: a
live cricket chase, scored ball by ball. About 30 minutes. No browser and no internet needed. The
teams and players are made up.

- **Code under test:** [`StrikeRate.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/StrikeRate.java),
  [`Batter.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/Batter.java) and
  [`Innings.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/Innings.java)
- **Tests:** [`StrikeRateTest.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/StrikeRateTest.java)
  and [`InningsTest.java`](../../src/test/java/io/github/logeshlodi/testng/cricket/InningsTest.java)
- **Test data:** [`src/test/resources/testdata/cricket-batters.csv`](../../src/test/resources/testdata/cricket-batters.csv)
- **Suite:** [`suites/cricket-worked-example.xml`](../../suites/cricket-worked-example.xml)
- **Run it all:** `./mvnw test -Dsuite=suites/cricket-worked-example.xml` (it is also part of `./mvnw test`)

## The match

Chennai Chargers are chasing 251 against Mumbai Mavericks. After 32 overs they are 182 for 3.
Rohan Iyer (64 off 58 balls) is on strike and Kabir Nair (31 off 37) is at the other end. Sanjay
Pillai bowls over 33: 4, 1, 0, 6, 2, 1.

```mermaid
sequenceDiagram
  participant S as Suite file
  participant N as TestNG
  participant T as InningsTest
  participant I as Innings
  S->>N: run the "smoke" group, then "regression"
  N->>T: @BeforeMethod newMatch()
  T->>I: Innings.chennaiAfter32Overs()
  N->>T: @Test firstBallIsAFour()
  T->>I: ball(4)
  I-->>T: score "CHE 186/3", overs "32.1"
  T->>T: assertThat(score).isEqualTo("CHE 186/3")
  N->>N: passed, so the tests that depend on it may run
```

## Step 0: test it by hand first

Before any code, work out what should happen. A scorer does this in their head every ball:

| Ball | Runs | You expect |
| --- | --- | --- |
| Before the over | | `CHE 182/3`, `32.0` overs, Iyer on strike, `Need 69 runs from 108 balls` |
| 32.1 | 4 | `CHE 186/3`, Iyer 68 off 59 (strike rate 115.3), Iyer still on strike |
| 32.2 | 1 | `CHE 187/3`, the batters cross: Nair on strike |
| 32.3 to 32.5 | 0, 6, 2 | Nair stays on strike (even runs), `CHE 195/3` |
| 32.6 | 1 | `CHE 196/3`, `33.0` overs. The single swaps ends, then the over ends and they swap again: Nair faces over 34 |
| After the over | | Nair 40 off 41, `Need 55 runs from 102 balls` |
| A ball of -1 runs | | Refused: no such thing |

This table is a set of **test cases**: what to do and what should happen. The rest of this page
turns each row into TestNG code.

## Step 1: many batters, one test (a data provider and a CSV file)

A strike rate is runs for every 100 balls: 64 off 58 is `64 × 100 ÷ 58 = 110.3`. The scorecard has
five batters, so the expected values live in a file, one line each:

```csv
batter,runs,balls,strikeRate
Rohan Iyer,64,58,110.3
```

A **data provider** reads the file and gives TestNG one row per batter. TestNG then runs the test
method once per row, and the report shows five results:

```java
@DataProvider(name = "batters")
public Object[][] batters() throws IOException { ... reads /testdata/cricket-batters.csv ... }

@Test(dataProvider = "batters", groups = { "smoke", "regression" })
public void matchesTheScorecard(String batter, int runs, int balls, String expectedStrikeRate) {
    assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(expectedStrikeRate);
}
```

The second data provider, `edgeCases`, lives in the code instead: 0 off 0 (no division by zero),
50 off 50 and 12 off 6. A new batter is a new line in the CSV file, with no new code.

## Step 2: a fresh match for every test (BeforeMethod)

Each test in `InningsTest` starts from the same moment, 182 for 3 after 32 overs:

```java
@BeforeMethod(alwaysRun = true)
public void newMatch() {
    innings = Innings.chennaiAfter32Overs();
}
```

`@BeforeMethod` runs before every `@Test` method, so no test sees the balls another test bowled.
`alwaysRun = true` matters in step 3: when a suite picks tests by group, set-up methods that belong
to no group are left out unless they say `alwaysRun`.

## Step 3: smoke first, then regression (groups in the suite file)

Every test belongs to one or more **groups**. The two quick checks that must pass first are in
`smoke`; every check is in `regression`:

```java
@Test(groups = { "smoke", "regression" })
public void startOfOver33() { ... }

@Test(groups = "regression")
public void endOfOverSwapsStrike() { ... }
```

The suite file runs each group in its own `<test>` block, the way a team runs a short smoke check
on every build and the full regression after it:

```xml
<test name="Smoke: the quick checks first">
  <groups><run><include name="smoke"/></run></groups>
  <classes> ... StrikeRateTest, InningsTest ... </classes>
</test>
```

Run it and the report shows 7 smoke results and 15 regression results.

## Step 4: skip what cannot pass (dependsOnMethods)

If the scorer cannot even record the first ball, there is no point checking the whole over: it
would fail for the same reason and hide the real problem. So the later tests depend on the earlier ones:

```java
@Test(groups = { "smoke", "regression" }, dependsOnMethods = "startOfOver33")
public void firstBallIsAFour() {
    innings.ball(4);
    assertThat(innings.score()).isEqualTo("CHE 186/3");
    assertThat(innings.striker()).isEqualTo(new Batter("Rohan Iyer", 68, 59));
}

@Test(groups = "regression", dependsOnMethods = "firstBallIsAFour")
public void endOfOverSwapsStrike() {
    innings.ball(4).ball(1).ball(0).ball(6).ball(2).ball(1);
    assertThat(innings.striker().name()).as("on strike for over 34").isEqualTo("Kabir Nair");
}
```

When `firstBallIsAFour` fails, TestNG marks `oddRunsSwapStrike` and `endOfOverSwapsStrike` as
**skipped**, not failed. The report then points at one cause, not three.

Each test still builds its own match in `@BeforeMethod`: the dependency decides the order and the
skipping, never the data. Sharing one match between tests is the classic mistake.

## Step 5: a wrong ball must be refused (expectedExceptions)

Some tests pass only when the code throws an error:

```java
@Test(groups = "regression", expectedExceptions = IllegalArgumentException.class,
        expectedExceptionsMessageRegExp = "Runs off one ball must be 0 to 6.*")
public void negativeRunsAreRefused() {
    innings.ball(-1);
}
```

If `ball(-1)` did not throw, or threw a different error, the test would fail.
`noBallAfterTheChaseIsWon` does the same for a ball bowled after Chennai reach 251.

## Step 6: read the report

Run `./mvnw test -Dsuite=suites/cricket-worked-example.xml`, then open
`target/surefire-reports/index.html`. You will find:

- two `<test>` blocks, "Smoke" and "Regression", each with its own count;
- one line per batter for `matchesTheScorecard`, with the row's values;
- the `description` of each test, such as "32.1: Pillai to Iyer, FOUR".

## Break it on purpose

Make each change, run the suite, read the failure, then put it back.

1. In the CSV file, change Rohan Iyer's runs from 64 to 65. Only his row of `matchesTheScorecard`
   fails (once in the smoke block and once in the regression block).
2. In `Innings.ball`, put `//` in front of the `swapEnds()` under "the next over is bowled from the
   other end". Only `endOfOverSwapsStrike` fails: Iyer would face over 34.
3. In `Innings.ball`, change `runs += runsOffTheBall;` to `runs += runsOffTheBall + 1;`.
   `firstBallIsAFour` fails, and `oddRunsSwapStrike` and `endOfOverSwapsStrike` are **skipped**
   because they depend on it.

## What you used, and where it is taught

| Step | Idea | Chapter |
| --- | --- | --- |
| 1 | `@DataProvider`, test data from a file | [Chapter 3](03-data-and-framework.md) |
| 2 | `@BeforeMethod`, `alwaysRun` | [Chapter 1](01-testng-basics.md) |
| 3 | Groups in a suite file | [Chapter 1](01-testng-basics.md) |
| 4 | `dependsOnMethods`, skipped tests | [Chapter 1](01-testng-basics.md) |
| 5 | `expectedExceptions` | [Chapter 1](01-testng-basics.md) |
| 6 | Reports | [Chapter 4](04-grid-cloud-ci-reports.md) |
