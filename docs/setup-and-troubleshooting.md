# Setup and troubleshooting

## 1. Install

| Tool | How |
|------|-----|
| Java 21 (LTS) or newer | [Eclipse Temurin](https://adoptium.net/) or your package manager. Check with `java -version`. |
| Maven | Not required: the project includes the Maven wrapper (`mvnw`, `mvnw.cmd`), which downloads Maven 3.9.11 on first use. |
| Git | To clone the repo. |
| Chrome and/or Firefox | For the browser examples. Selenium Manager downloads the matching driver. |
| Docker (optional) | For the Selenium Grid examples (`docker compose`). |

## 2. Get the code and build

```bash
git clone https://github.com/logeshlodi/TestNG_Maven.git
cd TestNG_Maven
./mvnw test          # Windows: mvnw.cmd test
```

The first run downloads dependencies; later runs are fast.

## 3. Run things

```bash
./mvnw test                                                  # offline suite (default)
./mvnw test -Dsuite=suites/browser.xml                       # browser examples
./mvnw test -Dsuite=suites/groups.xml                        # one topic
./mvnw test -Dtest=WaitTest                                  # one class
./mvnw test -Dtest=WaitTest#fluentWait                       # one method
BROWSER=firefox HEADLESS=true ./mvnw test -Dsuite=suites/browser.xml
```

PowerShell sets variables differently: `$env:BROWSER="firefox"; .\mvnw.cmd test "-Dsuite=suites/browser.xml"` (quote `-D` arguments in PowerShell).
You can also pass any setting as a property: `-DBROWSER=firefox`.

## 4. Reports

After a run, open `target/surefire-reports/index.html` (full TestNG report) or
`emailable-report.html` (one page). Failure screenshots are in `target/screenshots`.

## 5. Selenium Grid with Docker

```bash
docker compose up -d                       # hub + Chrome + Firefox nodes
# Grid UI: http://localhost:4444/ui
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/browser.xml
docker compose down
```

The compose file uses host networking so Grid browsers can open the local copies of the practice
pages (`PRACTICE_SITE=local`) that run inside the test JVM. That works on Linux. On Docker Desktop (Windows or Mac), remove the `network_mode: host`
lines, publish port 4444 on the hub, and run with `SITE_HOST=host.docker.internal`.

## 6. IDE setup

**IntelliJ IDEA:** File → Open → select `pom.xml` → Open as Project. Set the project SDK to
Java 21 (File → Project Structure). TestNG support is built in: right-click a class or a suite XML →
Run. Add settings under Run → Edit Configurations → Environment variables.

**Eclipse:** install "TestNG for Eclipse" from the Marketplace. File → Import → Maven → Existing Maven
Projects → select `TestNG_Maven`. Right-click a class or suite → Run As → TestNG Test. (The old
`.classpath`/`.project` files were removed; Eclipse recreates them from `pom.xml`.)

**VS Code:** install "Extension Pack for Java" (includes Maven and the Test Runner, which runs TestNG).
Open the `TestNG_Maven` folder. Run tests from the Testing view or with the terminal commands above.

## 7. CI

`.github/workflows/build.yml` runs on every push to `main` and every pull request:

- offline suite on Ubuntu and Windows (Java 21) and Ubuntu (Java 25),
- browser suite in headless Chrome and headless Firefox, and `desktop.xml` on a virtual screen,
- Grid suite against `docker compose`,

all on the local copies of the practice pages (`PRACTICE_SITE=local`).

`.github/workflows/live-sites.yml` runs every browser suite on the live practice sites, and the
cloud suite, on pull requests that change tests, every Monday and on demand (Actions tab → "Live
sites and cloud" → Run workflow). It does not block merging. See [live-sites.md](live-sites.md). To include cloud runs, add repository secrets
`SAUCE_USERNAME`, `SAUCE_ACCESS_KEY`, `BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY`.

Jenkins or Azure DevOps: run the same commands (`./mvnw -B test -Dsuite=...`) and publish
`target/surefire-reports/*.xml` with the JUnit publisher.

## 8. Troubleshooting

| Problem | Fix |
|---------|-----|
| `Tests run: 0` with `-Dtest=...` | The class name is wrong, or you are not in the repository root. |
| `Detected Java version ... requires at least 21` | Install Java 21+ and point `JAVA_HOME` at it. |
| `NoSuchDriverException` / Selenium Manager error | The browser isn't installed, or the network blocks driver downloads. Install the browser, or set `SE_OFFLINE=true` with a driver on `PATH`, or run on a Grid. |
| Browser window doesn't appear | `HEADLESS` defaults to true when the `CI` variable is set. Run with `HEADLESS=false`. |
| `AlertScreenshotTest` is skipped | It needs a visible local browser and a screen: `HEADLESS=false`, no `GRID_URL`. |
| Grid tests skipped | Set `GRID_URL`. |
| Grid browser shows "This site can't be reached" for localhost | The Grid can't reach your machine. Use host networking (Linux) or `SITE_HOST=host.docker.internal`. |
| Chrome crashes in Docker | Give the container shared memory: `shm_size: 2gb` (already in `docker-compose.yml`). |
| Cloud tests skipped | Set the `SAUCE_*` or `BROWSERSTACK_*` variables. |
| A test fails on a live site but passes with `PRACTICE_SITE=local` | The public site is down, changed, or shows an advert over the element. The log prints the page's address, title and text; compare with the local copy in `src/test/resources/site`. |
| Suite path with spaces | The suites in `suites/` have none; quote your own: `-Dsuite="my suites/smoke.xml"`. |
| Dependabot suggests Surefire 3.6+ | It's ignored on purpose: 3.6+ no longer reads TestNG XML suites. |
