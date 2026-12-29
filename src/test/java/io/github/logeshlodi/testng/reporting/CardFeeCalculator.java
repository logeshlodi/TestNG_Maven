package io.github.logeshlodi.testng.reporting;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * A small piece of business logic for the Allure lesson to test: the fee a merchant pays on a card
 * payment. Debit cards cost 0.5%, credit cards 1.8%, and international cards 1% more on top. Every
 * fee is at least 0.10 and is rounded half up to two decimals.
 */
public final class CardFeeCalculator {

	public enum CardType { DEBIT, CREDIT }

	private static final BigDecimal MINIMUM_FEE = new BigDecimal("0.10");

	private CardFeeCalculator() {
	}

	public static BigDecimal fee(BigDecimal amount, CardType type, boolean international) {
		if (amount == null || amount.signum() <= 0) {
			throw new IllegalArgumentException("The amount must be more than zero");
		}
		BigDecimal rate = type == CardType.DEBIT ? new BigDecimal("0.005") : new BigDecimal("0.018");
		if (international) {
			rate = rate.add(new BigDecimal("0.01"));
		}
		BigDecimal fee = amount.multiply(rate).setScale(2, RoundingMode.HALF_UP);
		return fee.max(MINIMUM_FEE);
	}
}
