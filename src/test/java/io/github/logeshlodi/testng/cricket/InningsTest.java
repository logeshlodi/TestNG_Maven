package io.github.logeshlodi.testng.cricket;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * Steps 2 to 5 of the worked example: over 33 of the chase, ball by ball. Sanjay Pillai bowls
 * 4, 1, 0, 6, 2, 1.
 *
 * <ul>
 *   <li>{@code @BeforeMethod} gives every test a fresh match at 182 for 3, so no test depends on
 *       what another one changed. {@code alwaysRun = true} makes it run even when the suite picks
 *       tests by group: without it, a group filter would skip the set-up.</li>
 *   <li>{@code groups}: {@code smoke} for the two quick checks that must pass first,
 *       {@code regression} for every check. {@code suites/cricket-worked-example.xml} runs each
 *       group in its own {@code <test>}.</li>
 *   <li>{@code dependsOnMethods}: if the score is wrong before the first ball, or the first ball is
 *       scored wrongly, the later checks are skipped instead of failing for the same reason.</li>
 *   <li>{@code expectedExceptions}: the test passes only when the code refuses a wrong ball.</li>
 * </ul>
 */
public class InningsTest {

	private Innings innings;

	@BeforeMethod(alwaysRun = true)
	public void newMatch() {
		innings = Innings.chennaiAfter32Overs();
	}

	@Test(groups = { "smoke", "regression" }, description = "the scoreboard before over 33")
	public void startOfOver33() {
		assertThat(innings.score()).isEqualTo("CHE 182/3");
		assertThat(innings.overs()).isEqualTo("32.0");
		assertThat(innings.striker().name()).isEqualTo("Rohan Iyer");
		assertThat(innings.need()).isEqualTo("Need 69 runs from 108 balls");
	}

	@Test(groups = { "smoke", "regression" }, dependsOnMethods = "startOfOver33", description = "32.1: Pillai to Iyer, FOUR")
	public void firstBallIsAFour() {
		innings.ball(4);

		assertThat(innings.score()).isEqualTo("CHE 186/3");
		assertThat(innings.overs()).isEqualTo("32.1");
		assertThat(innings.striker()).isEqualTo(new Batter("Rohan Iyer", 68, 59));
		assertThat(innings.striker().strikeRate()).hasToString("115.3");
	}

	@Test(groups = "regression", dependsOnMethods = "firstBallIsAFour", description = "a single swaps the batters' ends")
	public void oddRunsSwapStrike() {
		innings.ball(4).ball(1);

		assertThat(innings.score()).isEqualTo("CHE 187/3");
		assertThat(innings.striker().name()).as("on strike after a single").isEqualTo("Kabir Nair");
	}

	@Test(groups = "regression", dependsOnMethods = "firstBallIsAFour", description = "the whole over: 4, 1, 0, 6, 2, 1")
	public void endOfOverSwapsStrike() {
		innings.ball(4).ball(1).ball(0).ball(6).ball(2).ball(1);

		assertThat(innings.score()).isEqualTo("CHE 196/3");
		assertThat(innings.overs()).isEqualTo("33.0");
		// The last ball was a single (Nair to Iyer's end), then the over ended (back again).
		assertThat(innings.striker().name()).as("on strike for over 34").isEqualTo("Kabir Nair");
		assertThat(innings.batter("Kabir Nair")).isEqualTo(new Batter("Kabir Nair", 40, 41));
		assertThat(innings.need()).isEqualTo("Need 55 runs from 102 balls");
	}

	@Test(groups = "regression", expectedExceptions = IllegalArgumentException.class,
			expectedExceptionsMessageRegExp = "Runs off one ball must be 0 to 6.*", description = "a negative score is refused")
	public void negativeRunsAreRefused() {
		innings.ball(-1);
	}

	@Test(groups = "regression", expectedExceptions = IllegalStateException.class, description = "no ball after the chase is won")
	public void noBallAfterTheChaseIsWon() {
		Innings lastOver = new Innings("CHE", 251, 250, 3, 290, new Batter("Rohan Iyer", 98, 80), new Batter("Kabir Nair", 60, 55));
		lastOver.ball(1);
		assertThat(lastOver.need()).isEqualTo("Won");

		lastOver.ball(0); // throws: the match is over
	}
}
