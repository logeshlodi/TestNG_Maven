package io.github.logeshlodi.testng.cricket;

import java.math.BigDecimal;

/**
 * One batter at the crease: name, runs and balls faced. A record, so it cannot change: every ball
 * makes a new {@code Batter} with the new totals.
 */
public record Batter(String name, int runs, int balls) {

	/** The same batter after one more ball, off which they scored {@code runsOffTheBall}. */
	Batter faced(int runsOffTheBall) {
		return new Batter(name, runs + runsOffTheBall, balls + 1);
	}

	public BigDecimal strikeRate() {
		return StrikeRate.of(runs, balls);
	}
}
