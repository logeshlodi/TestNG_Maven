package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.annotations.Factory;
import org.testng.annotations.Test;

/**
 * A {@code @Factory} method: it returns the test instances itself, so it can build them any way it
 * likes (from a file, a database, a loop). TestNG runs the {@code @Test} methods of every object
 * the method returns.
 *
 * <p>Dec 2026: new example (coverage round). See {@link FactoryTest} for a factory constructor fed
 * by a data provider.
 */
public class FactoryMethodTest {

	private final int quantity;
	private final double unitPrice;

	public FactoryMethodTest() {
		this(1, 1.0);
	}

	FactoryMethodTest(int quantity, double unitPrice) {
		this.quantity = quantity;
		this.unitPrice = unitPrice;
	}

	@Factory
	public static Object[] carts() {
		return new Object[] { new FactoryMethodTest(1, 9.99), new FactoryMethodTest(3, 2.50), new FactoryMethodTest(10, 0.99) };
	}

	@Test
	public void totalIsQuantityTimesPrice() {
		assertThat(quantity * unitPrice).isPositive().isGreaterThanOrEqualTo(unitPrice);
	}
}
