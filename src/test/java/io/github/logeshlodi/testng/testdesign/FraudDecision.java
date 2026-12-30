package io.github.logeshlodi.testng.testdesign;

/**
 * Four conditions decide what happens to a card payment. The rules, as a business analyst would
 * write them:
 * <ol>
 *   <li>A high-risk merchant category (gambling, crypto) on an international card is declined.</li>
 *   <li>Otherwise a card-not-present payment over the threshold needs 3-D Secure (step up).</li>
 *   <li>Otherwise an international payment over the threshold needs step up.</li>
 *   <li>Everything else is approved.</li>
 * </ol>
 */
public final class FraudDecision {

	public enum Outcome { APPROVE, STEP_UP, DECLINE }

	private FraudDecision() {
	}

	public static Outcome decide(boolean international, boolean highRiskMerchant, boolean overThreshold,
			boolean cardPresent) {
		if (international && highRiskMerchant) {
			return Outcome.DECLINE;
		}
		if (!cardPresent && overThreshold) {
			return Outcome.STEP_UP;
		}
		if (international && overThreshold) {
			return Outcome.STEP_UP;
		}
		return Outcome.APPROVE;
	}
}
