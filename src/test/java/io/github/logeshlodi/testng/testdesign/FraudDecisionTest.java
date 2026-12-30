package io.github.logeshlodi.testng.testdesign;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.Set;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.testdesign.FraudDecision.Outcome;

/**
 * A decision table: every combination of the four conditions (2^4 = 16 rules) with the expected
 * outcome written next to it, the way the table is reviewed with the business. Writing the full table
 * is what finds the gaps in a specification, for example "what if the card is present, international
 * and over the threshold at a normal merchant?".
 *
 * <p>Columns: international, high-risk merchant, over threshold, card present, expected outcome.
 * A dash in the comments marks a condition that does not matter for that rule (the table can be
 * collapsed to fewer rows once that is agreed).
 */
public class FraudDecisionTest {

	private static final boolean Y = true;
	private static final boolean N = false;

	@DataProvider(name = "decisionTable")
	public Object[][] decisionTable() {
		return new Object[][] {
			// R1-R4: international + high-risk -> DECLINE (threshold and presence: -)
			{ "R1", Y, Y, Y, Y, Outcome.DECLINE },
			{ "R2", Y, Y, Y, N, Outcome.DECLINE },
			{ "R3", Y, Y, N, Y, Outcome.DECLINE },
			{ "R4", Y, Y, N, N, Outcome.DECLINE },
			// R5-R8: international, normal merchant
			{ "R5", Y, N, Y, Y, Outcome.STEP_UP },
			{ "R6", Y, N, Y, N, Outcome.STEP_UP },
			{ "R7", Y, N, N, Y, Outcome.APPROVE },
			{ "R8", Y, N, N, N, Outcome.APPROVE },
			// R9-R12: domestic, high-risk merchant (not declined: the rule is international + high-risk)
			{ "R9", N, Y, Y, Y, Outcome.APPROVE },
			{ "R10", N, Y, Y, N, Outcome.STEP_UP },
			{ "R11", N, Y, N, Y, Outcome.APPROVE },
			{ "R12", N, Y, N, N, Outcome.APPROVE },
			// R13-R16: domestic, normal merchant
			{ "R13", N, N, Y, Y, Outcome.APPROVE },
			{ "R14", N, N, Y, N, Outcome.STEP_UP },
			{ "R15", N, N, N, Y, Outcome.APPROVE },
			{ "R16", N, N, N, N, Outcome.APPROVE },
		};
	}

	@Test(dataProvider = "decisionTable", description = "each rule of the decision table")
	public void rule(String rule, boolean international, boolean highRisk, boolean overThreshold,
			boolean cardPresent, Outcome expected) {
		assertThat(FraudDecision.decide(international, highRisk, overThreshold, cardPresent)).as(rule)
				.isEqualTo(expected);
	}

	@Test(description = "the table is complete: all 16 combinations, none twice")
	public void tableCoversEveryCombination() {
		Set<String> combinations = new HashSet<>();
		for (Object[] row : decisionTable()) {
			combinations.add("" + row[1] + row[2] + row[3] + row[4]);
		}
		assertThat(combinations).hasSize(16);
		assertThat(decisionTable().length).isEqualTo(16);
	}
}
