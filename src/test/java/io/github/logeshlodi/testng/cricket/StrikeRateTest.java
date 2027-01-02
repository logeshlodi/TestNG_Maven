package io.github.logeshlodi.testng.cricket;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Step 1 of the worked example: the strike rate of every batter on the scorecard.
 *
 * <p>{@code @DataProvider} reads {@code src/test/resources/testdata/cricket-batters.csv}, one row per
 * batter, so one test method runs five times and the report shows one line per batter. The expected
 * strike rate is in the data, not in the code: a new batter is a new line in the file.
 */
public class StrikeRateTest {

	@DataProvider(name = "batters")
	public Object[][] batters() throws IOException {
		try (InputStream csv = Objects.requireNonNull(getClass().getResourceAsStream("/testdata/cricket-batters.csv"));
				BufferedReader reader = new BufferedReader(new InputStreamReader(csv, StandardCharsets.UTF_8))) {
			List<String> lines = reader.lines().skip(1).filter(line -> !line.isBlank()).toList(); // skip the header
			Object[][] rows = new Object[lines.size()][];
			for (int i = 0; i < lines.size(); i++) {
				String[] cells = lines.get(i).split(",");
				rows[i] = new Object[] { cells[0], Integer.parseInt(cells[1]), Integer.parseInt(cells[2]), cells[3] };
			}
			return rows;
		}
	}

	@Test(dataProvider = "batters", groups = { "smoke", "regression" }, description = "strike rate of each batter in the CSV file")
	public void matchesTheScorecard(String batter, int runs, int balls, String expectedStrikeRate) {
		assertThat(StrikeRate.of(runs, balls)).as(batter).hasToString(expectedStrikeRate);
	}

	@DataProvider(name = "edgeCases")
	public Object[][] edgeCases() {
		return new Object[][] {
			{ "not faced a ball yet (no division by zero)", 0, 0, "0.0" },
			{ "exactly a run a ball", 50, 50, "100.0" },
			{ "a six every three balls", 12, 6, "200.0" },
		};
	}

	@Test(dataProvider = "edgeCases", groups = "regression", description = "the cases a scorer knows by heart")
	public void knownEdgeCases(String example, int runs, int balls, String expectedStrikeRate) {
		assertThat(StrikeRate.of(runs, balls)).as(example).hasToString(expectedStrikeRate);
	}

	@Test(groups = "regression", expectedExceptions = IllegalArgumentException.class,
			expectedExceptionsMessageRegExp = "Runs and balls cannot be negative.*",
			description = "a negative score is refused")
	public void negativeRunsAreRefused() {
		StrikeRate.of(-1, 10);
	}
}
