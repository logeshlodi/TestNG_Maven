package io.github.logeshlodi.testng.reporting;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import io.qameta.allure.Attachment;
import io.qameta.allure.Step;

/**
 * Steps for the Allure lesson. Each method marked {@code @Step} shows up as one line in the report,
 * with its parameters filled into the name ({@code {amount}}). The AspectJ agent set up in
 * {@code pom.xml} is what records the calls; without it the methods still run, but the report
 * shows no steps. {@code @Attachment} saves what the method returns as a file in the report.
 */
public class PaymentSteps {

	@Step("Calculate the fee for {amount} on a {type} card (international: {international})")
	public BigDecimal calculateFee(BigDecimal amount, CardFeeCalculator.CardType type, boolean international) {
		return CardFeeCalculator.fee(amount, type, international);
	}

	@Step("Check that the fee is {expected}")
	public void checkFee(BigDecimal actual, BigDecimal expected) {
		assertThat(actual).isEqualByComparingTo(expected);
	}

	@Attachment(value = "Fee receipt", type = "application/json", fileExtension = ".json")
	public String receipt(BigDecimal amount, BigDecimal fee) {
		return """
				{"amount": "%s", "fee": "%s", "currency": "EUR"}
				""".formatted(amount, fee);
	}
}
