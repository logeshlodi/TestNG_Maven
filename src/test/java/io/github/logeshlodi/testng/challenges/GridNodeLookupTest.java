package io.github.logeshlodi.testng.challenges;

import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

import org.openqa.selenium.By;
import org.openqa.selenium.firefox.FirefoxOptions;
import org.openqa.selenium.firefox.FirefoxProfile;
import org.openqa.selenium.json.Json;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.remote.SessionId;
import org.testng.SkipException;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.config.Settings;
import io.github.logeshlodi.testng.support.Site;

/**
 * Runs a download on Selenium Grid 4 and prints which Grid node ran the session.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The old version called the Grid 3 endpoint {@code /grid/api/testsession}, which Grid 4 removed,
 *       and used Apache HttpClient and Gson, which Selenium no longer ships. This version asks
 *       Grid 4's GraphQL endpoint with the JDK's own {@link HttpClient} and Selenium's {@link Json}.</li>
 *   <li>The Grid address comes from {@code GRID_URL} instead of a fixed LAN IP address.</li>
 *   <li>DesiredCapabilities are replaced by browser options, the Selenium 4 way.</li>
 *   <li>Dec 2026: the download comes from Selenium's own download page,
 *       {@code www.selenium.dev/selenium/web/downloads/download.html}, instead of a file that only
 *       existed in the local practice site (which the Grid reaches through host networking with
 *       {@code PRACTICE_SITE=local}).</li>
 * </ul>
 *
 * <p>Start a local Grid with Docker:
 * {@code docker run -d -p 4444:4444 --shm-size=2g selenium/standalone-firefox}
 * then run with {@code -DGRID_URL=http://localhost:4444}.
 */
public class GridNodeLookupTest {

	private RemoteWebDriver driver;
	private String gridUrl;

	@BeforeClass
	public void setup() throws Exception {
		gridUrl = Settings.get("GRID_URL");
		if (gridUrl == null) {
			throw new SkipException("Set GRID_URL (for example http://localhost:4444) to run this Grid example");
		}

		FirefoxProfile profile = new FirefoxProfile();
		profile.setPreference("browser.download.folderList", 2);
		profile.setPreference("browser.download.manager.showWhenStarting", false);
		profile.setPreference("browser.helperApps.neverAsk.saveToDisk",
				"application/octet-stream,image/png,text/plain");

		FirefoxOptions options = new FirefoxOptions();
		options.setProfile(profile);

		driver = new RemoteWebDriver(URI.create(gridUrl).toURL(), options);
		driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(20));
	}

	@Test(groups = "grid")
	public void printNodeAndDownload() throws Exception {
		String nodeUri = nodeUriFor(driver.getSessionId());
		System.out.println("Session ran on node: " + nodeUri);
		assertThat(nodeUri).startsWith("http");
		driver.get(Site.page("https://www.selenium.dev/selenium/web/downloads/download.html", "seleniumdev/downloads/download.html"));
		driver.findElement(By.linkText("File 1")).click();
	}

	/** Asks Grid 4's GraphQL API which node holds the session. */
	@SuppressWarnings("unchecked")
	private String nodeUriFor(SessionId sessionId) throws Exception {
		String query = "{ session (id: \"" + sessionId + "\") { nodeUri } }";
		String body = new Json().toJson(Map.of("query", query));

		HttpRequest request = HttpRequest.newBuilder(URI.create(gridUrl.replaceAll("/wd/hub/?$", "") + "/graphql"))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body))
				.build();
		String response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString()).body();

		Map<String, Object> json = new Json().toType(response, Map.class);
		Map<String, Object> data = (Map<String, Object>) json.get("data");
		Map<String, Object> session = data == null ? null : (Map<String, Object>) data.get("session");
		if (session == null) {
			return "unknown (errors: " + json.getOrDefault("errors", List.of()) + ")";
		}
		return String.valueOf(session.get("nodeUri"));
	}

	@AfterClass(alwaysRun = true)
	public void tearDown() {
		if (driver != null) {
			driver.quit();
		}
	}
}
