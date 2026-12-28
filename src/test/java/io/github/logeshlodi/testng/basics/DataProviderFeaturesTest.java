package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;

import org.testng.annotations.Test;

/**
 * More {@code @DataProvider} features: providers in another class ({@code dataProviderClass}), a
 * lazy {@code Iterator<Object[]>} provider, and a provider that gives each test method its own
 * data. The first steps with data providers are in {@link DataProviderTest}.
 *
 * <p>Dec 2026: new example (coverage round). The providers are in {@link TestDataProviders}.
 */
public class DataProviderFeaturesTest {

	@Test(dataProvider = "cardNumbers", dataProviderClass = TestDataProviders.class)
	public void luhnCheck(String cardNumber, boolean expectedValid) {
		assertThat(passesLuhn(cardNumber)).as(cardNumber).isEqualTo(expectedValid);
	}

	@Test(dataProvider = "lazyRows", dataProviderClass = TestDataProviders.class)
	public void square(int number, int expectedSquare) {
		assertThat(number * number).isEqualTo(expectedSquare);
	}

	@Test(dataProvider = "perMethod", dataProviderClass = TestDataProviders.class)
	public void toUpperCase(String input, String expected) {
		assertThat(input.toUpperCase(Locale.ROOT)).isEqualTo(expected);
	}

	@Test(dataProvider = "perMethod", dataProviderClass = TestDataProviders.class)
	public void toLowerCase(String input, String expected) {
		assertThat(input.toLowerCase(Locale.ROOT)).isEqualTo(expected);
	}

	/** The Luhn check digit rule that card numbers follow (payments domain). */
	static boolean passesLuhn(String digits) {
		int sum = 0;
		boolean doubleIt = false;
		for (int i = digits.length() - 1; i >= 0; i--) {
			int digit = digits.charAt(i) - '0';
			if (doubleIt) {
				digit *= 2;
				if (digit > 9) {
					digit -= 9;
				}
			}
			sum += digit;
			doubleIt = !doubleIt;
		}
		return sum % 10 == 0;
	}
}
