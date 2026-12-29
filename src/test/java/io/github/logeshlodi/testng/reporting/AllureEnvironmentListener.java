package io.github.logeshlodi.testng.reporting;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;

import org.testng.ISuite;
import org.testng.ISuiteListener;

/**
 * Writes two optional files into the Allure results folder before the suite starts:
 * <ul>
 * <li>{@code environment.properties}: shown on the report's overview page (Java version, browser, site);</li>
 * <li>{@code categories.json}: rules that sort failures into groups such as "Product defects" and
 * "Test defects" (copied from {@code src/test/resources/allure/categories.json}).</li>
 * </ul>
 * Teams use this so whoever reads the report can see where and how the tests ran.
 */
public class AllureEnvironmentListener implements ISuiteListener {

	@Override
	public void onStart(ISuite suite) {
		Path results = Path.of(System.getProperty("allure.results.directory", "target/allure-results"));
		try {
			Files.createDirectories(results);
			String environment = String.join(System.lineSeparator(),
					"Suite=" + suite.getName(),
					"Java=" + System.getProperty("java.version"),
					"OS=" + System.getProperty("os.name"),
					"Browser=" + Objects.requireNonNullElse(System.getenv("BROWSER"), "chrome"),
					"Practice.site=" + Objects.requireNonNullElse(System.getenv("PRACTICE_SITE"), "live"));
			Files.writeString(results.resolve("environment.properties"), environment + System.lineSeparator());
			try (InputStream categories = getClass().getResourceAsStream("/allure/categories.json")) {
				if (categories != null) {
					Files.copy(categories, results.resolve("categories.json"), StandardCopyOption.REPLACE_EXISTING);
				}
			}
		} catch (IOException e) {
			throw new UncheckedIOException("Could not write the Allure environment files", e);
		}
	}
}
