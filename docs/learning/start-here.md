# Start here

This repository has 38 roadmap steps, 29 suite files and 78 test classes. Nobody needs all
of it on day one. Find the line that sounds like you, and follow it.

| You are | Start with | Then | Skip for now |
| --- | --- | --- | --- |
| A school or college student | [Start from zero](00-start-from-zero.md) | The [worked example](worked-example-cricket.md), then step 1 | Grid, cloud, Allure, the database lesson |
| A fresher in your first testing job | The [worked example](worked-example-cricket.md) | Steps 1 to 3 | Step 4 until step 3 works |
| A manual tester moving to automation | [Start from zero](00-start-from-zero.md), the part on manual and automated testing | The worked example's "test it by hand first", then steps 1 and 2 | Parallel runs and Grid until step 2 works |
| An automation engineer | The [architecture](../architecture.md) and the [cheat sheet](../cheat-sheet.md) | Steps 3 and 4, then [interview prep](../interview-prep.md) | Step 0 |
| Preparing for an interview | [Interview prep](../interview-prep.md) | Each chapter's quiz and "common mistake" | Nothing: read the mistakes in every chapter |

## What you need

- Java 21 or newer. See [Setup](../setup-and-troubleshooting.md).
- Nothing else for steps 0 and 1: `./mvnw` downloads Maven and the libraries, and those tests need no
  browser and no internet.
- Chrome or Firefox from step 2. Selenium Manager finds the browser driver for you. Add
  `-DPRACTICE_SITE=local` to use the copies of the practice pages in `src/test/resources/site`
  instead of the public practice sites.

## Your first ten minutes

```bash
git clone https://github.com/logeshlodi/learn-testng.git
cd learn-testng
./mvnw test                                                # the offline suite: every TestNG basic, no browser
./mvnw test -Dsuite=suites/cricket-worked-example.xml      # the cricket worked example on its own
```

On Windows, use `mvnw.cmd` instead of `./mvnw`. Then open `target/surefire-reports/index.html` in a
browser to see the report.

Then go to the [learning order](README.md).

## Keep these open beside you

- The [glossary](glossary.md), for any word you do not know.
- The [cheat sheet](../cheat-sheet.md), for commands and code you type often.
