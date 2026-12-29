package io.github.logeshlodi.testng.reporting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import io.github.logeshlodi.testng.reporting.CardFeeCalculator.CardType;
import io.qameta.allure.Allure;
import io.qameta.allure.Description;
import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Link;
import io.qameta.allure.Owner;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

/**
 * Allure reports, offline. Shows the parts of Allure used in real projects:
 * <ul>
 * <li>labels that build the report's Behaviors tree: {@code @Epic}, {@code @Feature}, {@code @Story};</li>
 * <li>{@code @Severity}, {@code @Owner}, {@code @Description} and {@code @Link};</li>
 * <li>steps two ways: {@code @Step} methods ({@link PaymentSteps}) and {@code Allure.step(...)} lambdas;</li>
 * <li>attachments: {@code @Attachment} and {@code Allure.attachment(...)};</li>
 * <li>data provider rows, which Allure lists as parameters of one test.</li>
 * </ul>
 * Run {@code ./mvnw test -Dsuite=suites/allure.xml}, then build the HTML report as
 * {@code docs/allure-reports.md} shows.
 */
@Epic("Card payments")
@Feature("Merchant fees")
@Owner("logeshlodi")
public class AllureReportTest {

	private final PaymentSteps steps = new PaymentSteps();

	@DataProvider(name = "fees")
	public Object[][] fees() {
		return new Object[][] {
				{ "100.00", CardType.DEBIT, false, "0.50" },
				{ "100.00", CardType.CREDIT, false, "1.80" },
				{ "100.00", CardType.CREDIT, true, "2.80" },
				{ "5.00", CardType.DEBIT, false, "0.10" }, // below the minimum fee
		};
	}

	@Test(dataProvider = "fees")
	@Story("Fee per card type")
	@Severity(SeverityLevel.CRITICAL)
	@Description("The fee depends on the card type and on whether the card is international. Each data row is one run of this test in the report.")
	public void feeDependsOnCardType(String amount, CardType type, boolean international, String expected) {
		BigDecimal fee = steps.calculateFee(new BigDecimal(amount), type, international);
		steps.checkFee(fee, new BigDecimal(expected));
		steps.receipt(new BigDecimal(amount), fee);
	}

	@Test
	@Story("Minimum fee")
	@Severity(SeverityLevel.NORMAL)
	@Link(name = "Allure TestNG documentation", url = "https://allurereport.org/docs/testng/")
	public void smallPaymentsPayTheMinimumFee() {
		BigDecimal fee = Allure.step("Calculate the fee for a 1.00 debit payment",
				() -> CardFeeCalculator.fee(new BigDecimal("1.00"), CardType.DEBIT, false));
		Allure.step("Check that the minimum fee of 0.10 applies", () -> assertThat(fee).isEqualByComparingTo("0.10"));
		Allure.attachment("Rule", "text/plain", "Every fee is at least 0.10, whatever the amount.");
	}

	@Test
	@Story("Invalid amounts")
	@Severity(SeverityLevel.MINOR)
	public void zeroAmountIsRejected() {
		Allure.parameter("amount", "0.00");
		Allure.step("A zero amount throws an error", step -> {
			step.parameter("card type", CardType.CREDIT);
			assertThatThrownBy(() -> CardFeeCalculator.fee(BigDecimal.ZERO, CardType.CREDIT, false))
					.isInstanceOf(IllegalArgumentException.class)
					.hasMessageContaining("more than zero");
		});
	}
}
