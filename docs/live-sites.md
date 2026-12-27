# Live practice sites

Every browser example opens the public practice page it was written for. Run it as it is and you
test a real site, the way you would test a real application:

```bash
./mvnw test -Dsuite="TestNG XML Folder/browser.xml"                       # live sites (default)
./mvnw test -Dsuite="TestNG XML Folder/browser.xml" -DPRACTICE_SITE=local # local copies, no internet
```

`PRACTICE_SITE` (environment variable or `-D` property) chooses: `live` (default) or `local`. Each
test names both addresses, for example
`page("https://the-internet.herokuapp.com/javascript_alerts", "theinternet/javascript_alerts.html")`
(see `support.Site`). The local copies in `src/test/resources/site/<site>/` keep the ids, names and
texts the locators use, so the same test passes on both.

## How CI runs them

| Workflow | Runs | Sites | Blocks a pull request? |
|----------|------|-------|------------------------|
| `build.yml` (Build and test) | offline suite; `browser.xml` in Chrome and Firefox; `firefox.xml`; `desktop.xml` on a virtual screen; `grid.xml` and `browser.xml` on a Docker Grid | local copies (`PRACTICE_SITE=local`) | yes |
| `live-sites.yml` (Live sites and cloud) | `browser.xml` (Chrome, and `TestNG_Parameters.xml` in Firefox too), `firefox.xml`, `live-sites.xml`, `desktop.xml` on Xvfb, `grid.xml` on a Docker Grid, `cloud.xml` | live sites | no: the sites are not ours. Runs on pull requests that change tests, every Monday and by hand (Actions, "Live sites and cloud", Run workflow) |

Each step prints its totals and every failed or skipped test with the reason in the log and the job
summary. A failed browser test also prints the page's address, title and the start of its text, and
saves a screenshot in `target/screenshots`.

Only these are skipped in the live run, because they need something CI does not have:

| Test | Needs |
|------|-------|
| `gridScript.JqueryUi` (Sauce Labs) | your `SAUCE_USERNAME`, `SAUCE_ACCESS_KEY` repository secrets |
| `TestNG_Maven.UploadFiles.uploadOnBrowserStack` | your `BROWSERSTACK_USERNAME`, `BROWSERSTACK_ACCESS_KEY` repository secrets |

## What changed in December 2026

Before, every browser example opened only the local practice pages, and those pages were written
for this repository, so CI passed while nobody knew whether the lessons still worked on a real site.
The live suite held three Leaftaps tests, and all three were failing. Now every example has a live
page again, and the local copies follow those live pages.

| Example | Live page now | Before | Why it changed |
|---------|---------------|--------|----------------|
| `TestNG_Maven.SimpleTest`, `TestNG_Maven.SetDeviceMode` | [the-internet home](https://the-internet.herokuapp.com/) | local home page | toolsqa.com (the original) changed its title and shows adverts |
| `AlertExamples` | the-internet `/javascript_alerts` and `/entry_ad` (modal window); the multi-line alert is opened with JavaScript | local copy of LeafGround's old alert page | LeafGround's old `pages/Alert.html` is gone |
| `challenge.AlertSnap` | the-internet `/javascript_alerts` | local alert page; always skipped in CI | now runs in `desktop.xml` on a virtual screen |
| `ButtonExamples` | [LeafGround button.xhtml](https://www.leafground.com/button.xhtml), buttons found from their headings | local copy of the old `Button.html` | LeafGround's new page; fixed colour and size checks belonged to the old page |
| `EditFieldsExamples`, `JavaScriptExecutorExamples` | [LeafGround input.xhtml](https://www.leafground.com/input.xhtml), fields found from their headings | local copy of the old `Edit.html` | LeafGround's new page |
| `DropDownExamples`, `framework.pages.DropdownPage`, `TestNG_invocationCountExamples`, `TestNG_threadPoolSize_TimeoutExamples`, `PageObjectExamples` (drop-downs) | [selenium.dev formPage.html](https://www.selenium.dev/selenium/web/formPage.html) | local copy of LeafGround's old drop-down page | LeafGround's new drop-downs are drawn by its framework, so `Select` can't drive them |
| `FrameExamples`, `challenge.ZoomPage` | [jqueryui.com/draggable](https://jqueryui.com/draggable/) | local copy | fixed in place: back on the page they were written for |
| `ShadowDomExamples` | [selenium.dev shadowRootPage.html](https://www.selenium.dev/selenium/web/shadowRootPage.html) | local page only | a public page with an open shadow root; the second test now shows that XPath fails inside a shadow root |
| `WaitExamples` | the-internet `/dynamic_loading/2` | local page (1.5 s) | the live page takes 5 s, so the waits allow 15 s |
| `WebTableExamples` | the-internet `/tables` (sums the Due column) | local course table | public practice table |
| `WindowExamples` | the-internet `/windows` | local page | public practice page |
| `framework.pages.LoginPage`, `PageObjectExamples` (login), `TestNG_dataProviderExamples`, `TestNG_ParametersExamples`, `myDriver.WrapperExamples` | the-internet `/login`, demo login `tomsmith` / `SuperSecretPassword!` printed on that page | local login page | public practice login |
| `challenge.DatePicker_KendoCalendar` | [jQuery UI datepicker demo](https://jqueryui.com/resources/demos/datepicker/default.html) | local calendar | the Telerik Kendo demo changed its markup and is slow |
| `challenge.DisableChromeNotification` | the-internet home; the permission is asked with JavaScript | local page | any https page can ask |
| `challenge.DownloadFiles`, `challenge.DownloadFiles2`, `challenge.SampleTest`, `challenge.SampleTestHttpClient5` | [selenium.dev downloads page](https://www.selenium.dev/selenium/web/downloads/download.html), `file_1.txt` | local text file | Selenium's own download page |
| `challenge.DownloadPDF` (Firefox) | [letcode.in/file](https://letcode.in/file), "Download PDF" | local PDF | public practice page with a PDF |
| `challenge.UploadFileUsingFileDetector` | [selenium.dev upload.html](https://www.selenium.dev/selenium/web/upload.html) (takes several files) | local page | files.fm changed; the test reads the chosen files and does not submit |
| `TestNG_Maven.UploadFiles` (Chrome, Firefox) | the-internet `/upload` | local page; the Firefox way was switched off | the test checks the chosen file and does not submit; the Firefox way runs in `firefox.xml` |
| `gridScript.CrystalCruises` | the-internet home, on the Grid | local home page | the Crystal Cruises page is gone |
| `gridScript.Leaftaps` | [Leaftaps login page](https://leaftaps.com/opentaps/control/main), on the Grid, now over https | in no suite, never ran | now in `grid.xml`; the login page works |
| `challenge.CreateLeadWithDataProvider_indices`, `dataBaseTesting.CreateLead` | [OrangeHRM demo](https://opensource-demo.orangehrmlive.com/web/index.php/auth/login): add an employee (PIM, Add Employee), demo login `Admin` / `admin123` printed on its login page | Leaftaps CRM, create a lead; all 3 failing live | Leaftaps' "Create Lead" link sends you back to "My Home" (the form opens only by its address), and its pages often took over a minute to load in CI. Same lesson: sign in, open a menu, fill a create form, save, check the saved record and read its id |
| `challenge.SendEmailReport` | no site: `SendEmailReportTest` builds the e-mail offline | a `main()` no suite ran | now checked in `offline.xml` without any mail server |

Uploads only choose the file (a small picture made for this repository) and do not press the
upload button, so nothing is sent to the public sites. Only the BrowserStack example uploads, and
only with your own account.
