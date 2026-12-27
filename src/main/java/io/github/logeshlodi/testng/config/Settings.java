package io.github.logeshlodi.testng.config;

/**
 * One place to read settings and secrets.
 *
 * <p>Why: credentials must never be typed into source code, because anything committed to a public
 * repo stays in its git history for good. Each value is looked up in this order:
 * <ol>
 *   <li>an environment variable (how CI secrets reach the build),</li>
 *   <li>a JVM system property, for example {@code mvn test -DSAUCE_USERNAME=me},</li>
 *   <li>the default given by the caller, if any.</li>
 * </ol>
 */
public final class Settings {

	private Settings() {
	}

	/** Returns the value, or {@code null} when it is not set anywhere. */
	public static String get(String name) {
		return get(name, null);
	}

	/** Returns the value, or {@code defaultValue} when it is not set anywhere. */
	public static String get(String name, String defaultValue) {
		String value = System.getenv(name);
		if (isBlank(value)) {
			value = System.getProperty(name);
		}
		return isBlank(value) ? defaultValue : value;
	}

	/** True when every name has a non-blank value. Handy for skipping tests that need an account. */
	public static boolean allPresent(String... names) {
		for (String name : names) {
			if (isBlank(get(name))) {
				return false;
			}
		}
		return true;
	}

	private static boolean isBlank(String value) {
		return value == null || value.isBlank();
	}
}
