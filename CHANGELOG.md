# Changelog

## Laptop examples brought in (December 2026)

- From the `laptop-files`/`laptop-filess` branches: `challenge/ActiveNodeDeterminer` and
  `challenge/SampleTestHttpClient5`, a second way to find a session's Grid node with Apache
  HttpClient 5 (added to `grid.xml`); the laptop `threadPoolSize = 4` variant runs as
  `TestNG_threadPoolSize_TimeoutExamples.dropDownOnFourThreads` (in `browser.xml`), checked against the
  default 2-thread run by `poolSizeLimitsTheThreads`. HttpClient 5.7 added in test scope.
- New `docs/LAPTOP-EXAMPLES.md` maps each laptop edit to the modernized code.

## Project folder flattened (December 2026)

- The project files moved from the `TestNG_Maven/` subfolder to the repository root, so a clone opens
  straight into the project. CI, Dependabot, ignore rules and docs now use root paths.

## 1.0.0 (December 2026), modernization

### Security
- Sauce Labs, BrowserStack, SMTP and database credentials read from environment variables
  (`config.Settings`) instead of code (#10, #11).

### Build
- Java 21, Selenium 4.55.0, TestNG 7.13.0, Jakarta Mail, AssertJ, H2; unused libraries removed;
  Surefire pinned to 3.5.6 for TestNG XML suites; Maven wrapper; enforcer (#11, #12).

### Examples
- Examples moved to `src/test/java` and run by Maven; every example asserts its result (#12).
- Local practice site replaces dead demo sites (#12).
- New lessons: waits, frames, windows, web tables, shadow DOM, JavaScriptExecutor, page objects,
  Excel data provider, JDBC with H2, device emulation, Grid downloads (#12).

### Framework
- `DriverFactory` (ThreadLocal, BROWSER, HEADLESS, GRID_URL), `BrowserType`, page objects, screenshot
  listener; keyword wrapper fixed (#12).

### CI
- GitHub Actions: offline suite on Ubuntu and Windows (Java 21, 25), headless Chrome and Firefox,
  Selenium Grid in Docker; weekly live-site and cloud run; Dependabot (#11, #12).

### Docs
- README, learning roadmap, interview preparation, framework design, setup and troubleshooting,
  modernization report, contributing and security guides (#13).

## 0.0.1 (November 2021)
- Initial TestNG and Selenium learning examples.
