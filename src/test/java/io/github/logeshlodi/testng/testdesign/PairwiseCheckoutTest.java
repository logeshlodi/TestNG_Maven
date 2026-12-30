package io.github.logeshlodi.testng.testdesign;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

/**
 * Pairwise (all-pairs) testing. Four parameters with 3, 3, 4 and 3 values give 108 full combinations.
 * Most defects are caused by one value or by an interaction of two, so a set of cases that holds
 * every pair of values once finds most of them with far fewer runs.
 */
public class PairwiseCheckoutTest {

	static final List<List<String>> PARAMETERS = List.of(
			List.of("chrome", "firefox", "safari"),
			List.of("desktop-web", "mobile-web", "app-webview"),
			List.of("CARD", "UPI", "NETBANKING", "WALLET"),
			List.of("INR", "USD", "EUR"));

	@Test(description = "the pairwise set covers every pair and is much smaller than the full matrix")
	public void pairwiseSetIsSmallAndComplete() {
		List<List<String>> rows = Pairwise.allPairs(PARAMETERS);
		Set<String> covered = new HashSet<>();
		rows.forEach(row -> covered.addAll(Pairwise.pairsIn(row)));

		assertThat(Pairwise.cartesian(PARAMETERS)).hasSize(108);
		assertThat(covered).containsAll(Pairwise.pairsOf(PARAMETERS));
		assertThat(rows.size()).isLessThanOrEqualTo(20).isGreaterThanOrEqualTo(12);
	}

	@DataProvider(name = "pairwiseCases")
	public Object[][] pairwiseCases() {
		return Pairwise.allPairs(PARAMETERS).stream().map(List::toArray).toArray(Object[][]::new);
	}

	/**
	 * The test that the pairwise rows drive. The oracle is the business rule written out on its own:
	 * UPI and net banking only in INR, wallets never in the app's web view, cards everywhere.
	 */
	@Test(dataProvider = "pairwiseCases", description = "checkout offers the right methods for each pairwise case")
	public void checkoutOffersTheRightMethods(String browser, String channel, String method, String currency) {
		boolean expected = switch (method) {
			case "CARD" -> true;
			case "UPI", "NETBANKING" -> "INR".equals(currency);
			case "WALLET" -> !"app-webview".equals(channel);
			default -> false;
		};

		assertThat(Checkout.offered(channel, currency).contains(method))
				.as("%s on %s in %s via %s", method, channel, currency, browser).isEqualTo(expected);
	}
}
