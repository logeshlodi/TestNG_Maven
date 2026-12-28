# More ways: your earlier laptop examples

In December 2026 the uncommitted work from an old laptop clone was pushed to the `laptop-files`
and `laptop-filess` branches (old `TestNG_Maven/` subfolder layout, Selenium 4.38, Java 25 in the
pom). This page shows what from those commits now lives in the modernized layout, and where a
topic now has more than one way to do it. The laptop branches use the old class and folder names;
[migration-notes.md](migration-notes.md) maps each one to its current name.

| Topic (roadmap step) | Modernized way | Laptop way, kept as a second approach |
|----------------------|----------------|----------------------------------------|
| 32 Parallel execution: `threadPoolSize` | `ThreadPoolSizeTimeoutTest.dropDown()` with `threadPoolSize = 2` | The laptop value `threadPoolSize = 4` runs as its own test, `dropDownOnFourThreads()`, next to the default. `poolSizeLimitsTheThreads()` then checks that the 2-thread pool used at most 2 threads and the 4-thread pool used 3 (one per run). Both run in `browser.xml` in CI; compare the "Running on thread" lines. |
| 34 Selenium Grid: which node ran my session? | `challenges/GridNodeLookupTest`: JDK `java.net.http.HttpClient` asks Grid 4's GraphQL endpoint | `challenges/ActiveNodeDeterminer` + `challenges/GridNodeLookupHttpClient5Test`: Apache HttpClient 5 (classic API) with the laptop's `ActiveNodeDeterminer`/`GridNode` design and its longer Firefox download profile. Both run in `grid.xml`. |

Run both Grid ways:

```bash
docker compose up -d
GRID_URL=http://localhost:4444 ./mvnw test -Dsuite=suites/grid.xml
docker compose down
```

## Laptop edits already covered by the modernized code

| Laptop edit | Where it already is |
|-------------|---------------------|
| `SendEmailReport` (now `SendEmailReportExample`): `javax.mail` imports changed to `jakarta.mail` | `challenges/SendEmailReportExample` already uses Jakarta Mail (Angus Mail) and reads the SMTP user, password and addresses from the environment. |
| `TestNG_alwaysRunEnabledExamples` (now `AlwaysRunEnabledTest`): typo in the `dependsOnMethods` class name fixed | Fixed on master by referring to the method by name alone: `dependsOnMethods = "login"`. |
| `TestNG_AnnotationTransformerExamples` (now `RetryAnnotationTransformer`): extra import `org.testng.internal.annotations.ITest` | Not needed: the class now implements the public `org.testng.IAnnotationTransformer` and uses no `ITest`. |
| `SampleTest` (now `GridNodeLookupTest`): Apache HttpClient 4 code moved to HttpClient 5 | Kept as the second approach above (`ActiveNodeDeterminer`). |
| `pom.xml`: newer versions of Selenium, TestNG, POI, MySQL, Jakarta Mail, plugins | The modernized pom has newer versions of all of them; only HttpClient 5 was added, for `ActiveNodeDeterminer`. |
| `TestNG XML Folder/*.xml` (now `suites/`): re-indented by the IDE | No content change, so the suite files stay as they are. |
| `testng.xml`: re-indented, and its class changed from `TestNG_Maven.AppTest` (a class that no longer existed) to `challenge.ZoomPage` | Restored as `suites/testng.xml`, running `challenges.ZoomPageTest` (see [migration-notes.md](migration-notes.md#restored-from-the-old-version)). |

## Kept out of git

IDE settings (`.classpath`, `.project`, `.settings/`) and TestNG run output (`test-output/`) are
created on your machine and are ignored by `.gitignore`. Delete the old `TestNG_Maven/` subfolder
in your laptop clone after pulling `main`; the project now sits at the repository root.
