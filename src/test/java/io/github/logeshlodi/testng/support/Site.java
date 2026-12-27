package io.github.logeshlodi.testng.support;

import io.github.logeshlodi.testng.config.Settings;

/**
 * Where the browser examples go: the public practice site they were written for (the default), or
 * a small local copy of that page served by {@link LocalSite}.
 *
 * <p>Each example names both, for example
 * {@code Site.page("https://the-internet.herokuapp.com/javascript_alerts", "theinternet/javascript_alerts.html")}.
 * The local copies keep the ids, names and texts the examples' locators use, so one test runs on
 * either. Setting {@code PRACTICE_SITE} (environment variable or {@code -D} property):
 * <ul>
 *   <li>{@code live} (default): the real practice site, the way you would test a real application;</li>
 *   <li>{@code local}: the copies in {@code src/test/resources/site}, no internet needed. The fast
 *       pull-request checks in {@code build.yml} use this, so a demo site that is down or changed
 *       can't block a merge; {@code live-sites.yml} runs everything on the live sites.</li>
 * </ul>
 *
 * <p>Dec 2026: added when every example moved back to a live practice site. Before, the browser
 * examples only ever opened the local pages, so nobody noticed when a live site changed.
 */
public final class Site {

	private Site() {
	}

	/** True unless {@code PRACTICE_SITE=local}. */
	public static boolean live() {
		return !"local".equalsIgnoreCase(Settings.get("PRACTICE_SITE", "live").trim());
	}

	/** The live address, or the local copy when {@code PRACTICE_SITE=local}. */
	public static String page(String liveUrl, String localCopy) {
		return live() ? liveUrl : LocalSite.page(localCopy);
	}

	/** Short name of the run, for messages: "live" or "local". */
	public static String mode() {
		return live() ? "live" : "local";
	}
}
