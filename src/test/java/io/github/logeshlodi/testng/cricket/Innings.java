package io.github.logeshlodi.testng.cricket;

/**
 * A one-day chase, ball by ball: the score, the overs, who is on strike and what is still needed.
 *
 * <p>Cricket rules it keeps: 6 balls make an over; an odd number of runs (1 or 3) swaps the batters'
 * ends; at the end of every over the batters swap ends again, because the next over is bowled from
 * the other end; the innings ends when the target is reached, 10 wickets fall or 50 overs are bowled.
 *
 * <p>To keep the example small it counts only runs off the bat and running, 0 to 6 off one ball.
 * A real scorer also counts wides, no-balls, byes and overthrows.
 */
public final class Innings {

	public static final int BALLS_PER_OVER = 6;
	public static final int BALLS_IN_FIFTY_OVERS = 50 * BALLS_PER_OVER;

	private final String team;
	private final int target;
	private int runs;
	private int wickets;
	private int balls;
	private Batter striker;
	private Batter nonStriker;

	public Innings(String team, int target, int runs, int wickets, int balls, Batter striker, Batter nonStriker) {
		this.team = team;
		this.target = target;
		this.runs = runs;
		this.wickets = wickets;
		this.balls = balls;
		this.striker = striker;
		this.nonStriker = nonStriker;
	}

	/**
	 * The worked example's match (made-up teams and players): Chennai Chargers chasing 251 against
	 * Mumbai Mavericks are 182 for 3 after 32 overs. Rohan Iyer (64 off 58) is on strike, Kabir Nair
	 * (31 off 37) at the other end, and Sanjay Pillai is about to bowl over 33.
	 */
	public static Innings chennaiAfter32Overs() {
		return new Innings("CHE", 251, 182, 3, 192, new Batter("Rohan Iyer", 64, 58), new Batter("Kabir Nair", 31, 37));
	}

	/** Records one ball off which the striker scored {@code runsOffTheBall}. */
	public Innings ball(int runsOffTheBall) {
		if (runsOffTheBall < 0 || runsOffTheBall > 6) {
			throw new IllegalArgumentException("Runs off one ball must be 0 to 6, not " + runsOffTheBall);
		}
		if (isOver()) {
			throw new IllegalStateException("The innings is over: " + score() + ", no more balls can be bowled");
		}
		runs += runsOffTheBall;
		balls += 1;
		striker = striker.faced(runsOffTheBall);
		if (runsOffTheBall % 2 == 1) {
			swapEnds(); // they crossed while running
		}
		if (balls % BALLS_PER_OVER == 0) {
			swapEnds(); // the next over is bowled from the other end
		}
		return this;
	}

	private void swapEnds() {
		Batter other = striker;
		striker = nonStriker;
		nonStriker = other;
	}

	/** As a scoreboard shows it, for example {@code CHE 182/3}. */
	public String score() {
		return team + " " + runs + "/" + wickets;
	}

	/** Completed overs and balls, for example {@code 32.1} after the first ball of over 33. */
	public String overs() {
		return balls / BALLS_PER_OVER + "." + balls % BALLS_PER_OVER;
	}

	public Batter striker() {
		return striker;
	}

	/** The batter with this name, at either end. */
	public Batter batter(String name) {
		if (striker.name().equals(name)) {
			return striker;
		}
		if (nonStriker.name().equals(name)) {
			return nonStriker;
		}
		throw new IllegalArgumentException(name + " is not batting");
	}

	/** For example {@code Need 69 runs from 108 balls}, or {@code Won} once the target is reached. */
	public String need() {
		return isWon() ? "Won" : "Need " + (target - runs) + " runs from " + (BALLS_IN_FIFTY_OVERS - balls) + " balls";
	}

	public boolean isWon() {
		return runs >= target;
	}

	public boolean isOver() {
		return isWon() || wickets == 10 || balls >= BALLS_IN_FIFTY_OVERS;
	}
}
