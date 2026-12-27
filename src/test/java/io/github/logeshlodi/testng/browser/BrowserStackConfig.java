package io.github.logeshlodi.testng.browser;

import io.github.logeshlodi.testng.config.Settings;

/**
 * BrowserStack hub address built from {@code BROWSERSTACK_USERNAME} and {@code BROWSERSTACK_ACCESS_KEY}
 * (the names BrowserStack's own SDK uses). Credentials never live in code.
 */
public final class BrowserStackConfig {

	public static final String HUB = "https://hub.browserstack.com/wd/hub";

	private BrowserStackConfig() {
	}

	public static boolean available() {
		return Settings.allPresent("BROWSERSTACK_USERNAME", "BROWSERSTACK_ACCESS_KEY");
	}

	public static String username() {
		return Settings.get("BROWSERSTACK_USERNAME");
	}

	public static String accessKey() {
		return Settings.get("BROWSERSTACK_ACCESS_KEY");
	}
}
