package io.github.logeshlodi.testng.framework;

import org.openqa.selenium.Capabilities;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.openqa.selenium.firefox.FirefoxOptions;

/**
 * The browsers this framework can start. Each constant knows its own options and local driver,
 * which is the <b>Strategy</b> pattern: {@link DriverFactory} asks the strategy and never needs an
 * if/else chain per browser. Adding Safari means adding one constant.
 */
public enum BrowserType {

	CHROME {
		@Override
		public ChromeOptions options(boolean headless) {
			ChromeOptions options = new ChromeOptions();
			if (headless) {
				options.addArguments("--headless=new");
			}
			// Stable window size so screenshots and responsive layouts match between machines.
			options.addArguments("--window-size=1366,768");
			return options;
		}

		@Override
		WebDriver local(Capabilities options) {
			return new ChromeDriver((ChromeOptions) options);
		}
	},

	FIREFOX {
		@Override
		public FirefoxOptions options(boolean headless) {
			FirefoxOptions options = new FirefoxOptions();
			if (headless) {
				options.addArguments("-headless");
			}
			options.addArguments("-width=1366", "-height=768");
			return options;
		}

		@Override
		WebDriver local(Capabilities options) {
			return new FirefoxDriver((FirefoxOptions) options);
		}
	},

	EDGE {
		@Override
		public EdgeOptions options(boolean headless) {
			EdgeOptions options = new EdgeOptions();
			if (headless) {
				options.addArguments("--headless=new");
			}
			options.addArguments("--window-size=1366,768");
			return options;
		}

		@Override
		WebDriver local(Capabilities options) {
			return new EdgeDriver((EdgeOptions) options);
		}
	};

	/** Browser options for this browser. Public so tests can add their own arguments first. */
	public abstract Capabilities options(boolean headless);

	abstract WebDriver local(Capabilities options);

	/** Typed shortcut for tests that add Chrome-only settings (prefs, mobile emulation). */
	public static ChromeOptions chromeOptions(boolean headless) {
		return (ChromeOptions) CHROME.options(headless);
	}

	/** Typed shortcut for tests that add Firefox-only settings (profiles). */
	public static FirefoxOptions firefoxOptions(boolean headless) {
		return (FirefoxOptions) FIREFOX.options(headless);
	}

	/** Parses "chrome", "Firefox", "EDGE" and so on. */
	public static BrowserType from(String name) {
		return valueOf(name.trim().toUpperCase());
	}
}
