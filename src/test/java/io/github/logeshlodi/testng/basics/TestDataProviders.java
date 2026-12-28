package io.github.logeshlodi.testng.basics;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.stream.IntStream;

import org.testng.annotations.DataProvider;

/**
 * Data providers kept in their own class, so many test classes can share them: a test names the
 * class with {@code dataProviderClass}. They must be {@code static} (or the class must have a
 * no-argument constructor).
 *
 * <p>Dec 2026: new example (coverage round), used by {@link DataProviderFeaturesTest}.
 */
public final class TestDataProviders {

	private TestDataProviders() {
	}

	/** Card numbers and whether they pass the Luhn check. These are public test numbers, not real cards. */
	@DataProvider(name = "cardNumbers")
	public static Object[][] cardNumbers() {
		return new Object[][] {
				{ "4242424242424242", true },
				{ "4242424242424241", false },
				{ "79927398713", true },
				{ "1234567812345678", false },
		};
	}

	/** An {@link Iterator}: rows are made one at a time, as the tests ask, so big data sets need not fit in memory. */
	@DataProvider(name = "lazyRows")
	public static Iterator<Object[]> lazyRows() {
		return IntStream.rangeClosed(1, 5).mapToObj(number -> new Object[] { number, number * number }).iterator();
	}

	/** A provider can ask which test it is feeding ({@link Method}) and give each different data. */
	@DataProvider(name = "perMethod")
	public static Object[][] perMethod(Method test) {
		if (test.getName().contains("Upper")) {
			return new Object[][] { { "card", "CARD" }, { "Visa", "VISA" } };
		}
		return new Object[][] { { "CARD", "card" }, { "Visa", "visa" } };
	}
}
