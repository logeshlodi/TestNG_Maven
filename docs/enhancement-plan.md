# Enhancement plan

Where this repository stands, and what to improve next, in order. The same page is in each of
these learning repositories. Tick items off in the pull request that does them.

## Where it stands (January 2027)

| Area | State |
| --- | --- |
| Topics | 38 roadmap steps, 29 suite files and 78 test classes, from the first `@Test` to a Grid in CI |
| Offline tests | `./mvnw test` runs 131 tests without a browser or the internet, in a few seconds |
| Browsers | Chrome and Firefox on every change, on local copies of the practice pages; a Docker Grid; live sites and cloud weekly |
| Beginner docs | [Start here](learning/start-here.md), [learning order](learning/README.md), five chapters, a [cricket worked example](learning/worked-example-cricket.md), [glossary](learning/glossary.md), [cheat sheet](cheat-sheet.md) |
| Architecture | [Three diagrams](architecture.md): the parts, one test run, CI |
| Interview prep | [interview-prep.md](interview-prep.md), plus a quiz in every chapter |
| CI | Offline suite on Ubuntu and Windows, each topic suite on its own, browser, Grid and Allure jobs, docs check, security scan, test summary |

## Done in the beginner-kit pull request

- [x] Beginner chapters that follow one [template](learning/chapter-template.md), with a cricket comparison for every idea
- [x] A worked example on a one-day chase: CSV data, `StrikeRate`, `Innings` and two TestNG test classes in the `cricket` package, with its own suite
- [x] Start here, learning order with Read, Run, Try and Check, glossary and cheat sheet
- [x] Architecture page with Mermaid diagrams
- [x] Docs check workflow: Markdown, links, diagrams and workflow files
- [x] Security workflow: CodeQL for Java and the workflows, a secret scan of new commits, a review of new dependencies
- [x] A test summary on the CI run's page after each suite

## Next, in order

1. **Rotate the old keys in git history.** The [modernization report](modernization-report.md) lists
   Sauce Labs, mail and database values that were removed from the code but stay in old commits. Only
   the account owner can rotate them; until then they count as known.
2. **More cricket for later topics.** A points-table page (web tables, roadmap step 22), a squad
   selector (drop-downs, step 15) and a fantasy-team form (page objects, step 30) as local practice
   pages, so chapters 2 and 3 get their own cricket examples.
3. **A `@Factory` cricket example.** The same checks for each format (T20, one-day, Test match), with
   the right number of overs for each, to show when a factory beats a data provider.
4. **Flaky-test report.** `RetryAnalyzer` already retries; list the tests that passed only on a retry
   in the CI summary, so flaky tests are fixed instead of hidden.
5. **Per-environment properties files** read by `config.Settings`, and Testcontainers MySQL for the
   database lesson, as the README's future enhancements list.
6. **A chapter on debugging a failed CI run:** reading the summary, downloading the artifacts,
   opening the screenshot and re-running one suite locally.

## Not planned

- Moving the pull-request checks to the live sites: the local copies keep every run repeatable, and
  `live-sites.yml` already covers the live pages every week.
- Replacing TestNG with JUnit 5: this repository exists to teach TestNG.
