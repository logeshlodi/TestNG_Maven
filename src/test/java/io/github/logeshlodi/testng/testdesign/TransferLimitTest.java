package io.github.logeshlodi.testng.testdesign;

import static io.github.logeshlodi.testng.testdesign.TransferLimit.DAILY;
import static io.github.logeshlodi.testng.testdesign.TransferLimit.MAXIMUM;
import static io.github.logeshlodi.testng.testdesign.TransferLimit.MINIMUM;
import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.testdesign.TransferLimit.Result;

/**
 * Equivalence partitioning and boundary value analysis.
 *
 * <p>Partitions: below the minimum, a valid amount, above the maximum (and, for the daily limit,
 * inside and over it). One value from inside each partition is enough to represent it. Bugs cluster
 * at the edges ({@code <} written as {@code <=}), so each boundary gets the value on it and one on
 * each side: min - 1, min, min + 1, max - 1, max, max + 1.
 */
public class TransferLimitTest {

	@DataProvider(name = "partitions")
	public Object[][] partitions() {
		return new Object[][] {
			{ "negative amount", -500L, 0L, Result.BELOW_MINIMUM },
			{ "zero", 0L, 0L, Result.BELOW_MINIMUM },
			{ "typical valid amount", 25_000_00L, 0L, Result.OK },
			{ "far above the maximum", 10_00_000_00L, 0L, Result.ABOVE_MAXIMUM },
		};
	}

	@Test(dataProvider = "partitions", description = "one value from each equivalence partition")
	public void onePerPartition(String partition, long amount, long sentToday, Result expected) {
		assertThat(TransferLimit.check(amount, sentToday)).as(partition).isEqualTo(expected);
	}

	@DataProvider(name = "boundaries")
	public Object[][] boundaries() {
		return new Object[][] {
			{ "min - 1", MINIMUM - 1, Result.BELOW_MINIMUM },
			{ "min", MINIMUM, Result.OK },
			{ "min + 1", MINIMUM + 1, Result.OK },
			{ "max - 1", MAXIMUM - 1, Result.OK },
			{ "max", MAXIMUM, Result.OK },
			{ "max + 1", MAXIMUM + 1, Result.ABOVE_MAXIMUM },
		};
	}

	@Test(dataProvider = "boundaries", description = "three-value boundary analysis on the per-transfer limits")
	public void perTransferBoundaries(String boundary, long amount, Result expected) {
		assertThat(TransferLimit.check(amount, 0)).as(boundary).isEqualTo(expected);
	}

	@DataProvider(name = "dailyBoundaries")
	public Object[][] dailyBoundaries() {
		long amount = 50_000_00L;
		return new Object[][] {
			{ "total one paisa under the daily limit", DAILY - amount - 1, amount, Result.OK },
			{ "total exactly on the daily limit", DAILY - amount, amount, Result.OK },
			{ "total one paisa over the daily limit", DAILY - amount + 1, amount, Result.DAILY_LIMIT_REACHED },
		};
	}

	@Test(dataProvider = "dailyBoundaries", description = "the daily limit is a boundary on the sum, not on one value")
	public void dailyLimitBoundaries(String boundary, long sentToday, long amount, Result expected) {
		assertThat(TransferLimit.check(amount, sentToday)).as(boundary).isEqualTo(expected);
	}

	@Test(description = "when two rules fail, the order of the checks decides the message the user sees")
	public void perTransferRuleWinsOverDailyRule() {
		assertThat(TransferLimit.check(MAXIMUM + 1, DAILY)).isEqualTo(Result.ABOVE_MAXIMUM);
	}
}
