package io.github.logeshlodi.testng.selenium;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.support.BaseTest;

/**
 * Links and images: find a link by its text ({@code linkText}, {@code partialLinkText}), check
 * every link's address with an HTTP request (a broken link answers 4xx or 5xx), and find broken
 * images (a picture that did not load has {@code naturalWidth} 0).
 *
 * <p>Why HTTP for links: clicking every link is slow and a browser hides the status code. Java's
 * own {@link HttpClient} asks each address once, without following redirects.
 *
 * <p>Dec 2026: new example (coverage round), on the-internet.herokuapp.com/status_codes (links to
 * pages that answer 200, 301, 404 and 500) and /broken_images (two of three pictures are missing).
 * The local copy of status_codes has the 200 and 404 links only, because the local server can't
 * answer 301 or 500.
 */
public class LinksAndImagesTest extends BaseTest {

	private static final String STATUS_CODES = "https://the-internet.herokuapp.com/status_codes";

	@Test
	public void findAndFollowALinkByItsText() {
		driver.get(page(STATUS_CODES, "theinternet/status_codes.html"));
		assertThat(driver.findElement(By.linkText("404")).isDisplayed()).isTrue();
		assertThat(driver.findElements(By.partialLinkText("0"))).hasSizeGreaterThanOrEqualTo(2);

		driver.findElement(By.linkText("200")).click();
		assertThat(driver.findElement(By.cssSelector(".example p")).getText()).contains("This page returned a 200 status code.");
	}

	@Test
	public void brokenLinksAnswerWithAnErrorCode() throws IOException, InterruptedException {
		driver.get(page(STATUS_CODES, "theinternet/status_codes.html"));
		HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER)
				.connectTimeout(Duration.ofSeconds(10)).build();

		Map<String, Integer> statusByLinkText = new TreeMap<>();
		for (WebElement link : driver.findElements(By.cssSelector(".example ul a"))) {
			String address = link.getDomProperty("href");   // the full address, as the browser resolved it
			HttpRequest request = HttpRequest.newBuilder(URI.create(address)).timeout(Duration.ofSeconds(20)).GET().build();
			statusByLinkText.put(link.getText(), http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode());
		}
		assertThat(statusByLinkText).containsKeys("200", "404");
		statusByLinkText.forEach((text, status) -> {
			boolean broken = status >= 400;
			assertThat(broken).as("link %s answered %d", text, status).isEqualTo(text.startsWith("4") || text.startsWith("5"));
		});
	}

	@Test
	public void brokenImagesHaveNoSize() {
		driver.get(page("https://the-internet.herokuapp.com/broken_images", "theinternet/broken_images.html"));
		List<WebElement> images = driver.findElements(By.cssSelector(".example img"));
		long broken = images.stream()
				.filter(image -> !(Boolean) ((JavascriptExecutor) driver).executeScript(
						"return arguments[0].complete && arguments[0].naturalWidth > 0;", image))
				.count();
		assertThat(images).hasSize(3);
		assertThat(broken).isEqualTo(2);
	}
}
