package io.github.logeshlodi.testng.testdesign;

import java.util.Set;

/**
 * Which payment methods a checkout offers, by country and channel. The pairwise lesson runs this
 * for every pair of browser, channel, method and currency: the kind of configuration matrix that
 * grows too big to test in full.
 */
public final class Checkout {

	private Checkout() {
	}

	/** Returns the methods offered; UPI only in INR, wallets not on the mobile app's web view. */
	public static Set<String> offered(String channel, String currency) {
		boolean inr = "INR".equals(currency);
		if ("app-webview".equals(channel)) {
			return inr ? Set.of("CARD", "UPI", "NETBANKING") : Set.of("CARD");
		}
		return inr ? Set.of("CARD", "UPI", "NETBANKING", "WALLET") : Set.of("CARD", "WALLET");
	}
}
