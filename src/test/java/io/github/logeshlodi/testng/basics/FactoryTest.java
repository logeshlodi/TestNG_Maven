package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import org.testng.ITest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Factory;
import org.testng.annotations.Test;

/**
 * {@code @Factory}: TestNG makes several instances of a test class, one per row of data, and runs
 * every test method on each. A {@code @DataProvider} feeds one method; a factory feeds a whole
 * class (all its methods share the instance's fields). Typical use: the same checks for each
 * screen size, market or user role.
 *
 * <p>{@link ITest#getTestName()} gives each instance its own name in the reports.
 *
 * <p>Dec 2026: new example (coverage round). See also {@link FactoryMethodTest}, a factory method
 * that builds the instances itself.
 */
public class FactoryTest implements ITest {

	private final String screen;
	private final int widthInPixels;

	@Factory(dataProvider = "screens")
	public FactoryTest(String screen, int widthInPixels) {
		this.screen = screen;
		this.widthInPixels = widthInPixels;
	}

	@DataProvider
	public static Object[][] screens() {
		return new Object[][] { { "phone", 390 }, { "tablet", 820 }, { "desktop", 1280 } };
	}

	@Override
	public String getTestName() {
		return "screen " + screen;
	}

	@Test
	public void widthFitsTheScreenType() {
		int[] range = switch (screen) {
		case "phone" -> new int[] { 320, 480 };
		case "tablet" -> new int[] { 600, 1024 };
		default -> new int[] { 1025, 3840 };
		};
		assertThat(widthInPixels).isBetween(range[0], range[1]);
	}

	@Test
	public void layoutColumnsGrowWithWidth() {
		int columns = widthInPixels < 600 ? 1 : widthInPixels < 1025 ? 2 : 3;
		assertThat(columns).isBetween(1, 3);
	}
}
