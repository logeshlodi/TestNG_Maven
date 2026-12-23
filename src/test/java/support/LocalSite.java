package support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import config.Settings;

/**
 * A tiny web server, started inside the test JVM, that serves the practice pages in
 * {@code src/test/resources/site}.
 *
 * <p>Why: public demo sites change or disappear (leafground's old pages, the Crystal Cruises
 * calendar and CrossBrowserTesting all went away), and then every example fails for a reason
 * that has nothing to do with Selenium. Local pages keep the examples about the technique and let
 * CI run them on every push. Enterprises do the same with test environments they control.
 *
 * <p>It uses the JDK's built-in {@link HttpServer}, so no extra library is needed.
 *
 * <p>Settings: {@code SITE_PORT} (default: any free port) and {@code SITE_HOST}, the name the
 * browser uses to reach this machine (default {@code localhost}; use {@code host.docker.internal}
 * when the browser runs in Docker without host networking).
 */
public final class LocalSite {

	private static final Map<String, String> TYPES = Map.of(
			"html", "text/html; charset=utf-8",
			"css", "text/css; charset=utf-8",
			"txt", "text/plain; charset=utf-8",
			"pdf", "application/pdf");

	private static HttpServer server;

	private LocalSite() {
	}

	/** Base address of the practice site, starting the server on first use. */
	public static synchronized String url() {
		if (server == null) {
			start();
		}
		return "http://" + Settings.get("SITE_HOST", "localhost") + ":" + server.getAddress().getPort() + "/";
	}

	/** Address of one practice page, for example {@code page("dropdown.html")}. */
	public static String page(String name) {
		return url() + name;
	}

	private static void start() {
		try {
			int port = Integer.parseInt(Settings.get("SITE_PORT", "0"));
			server = HttpServer.create(new InetSocketAddress(port), 0);
			server.createContext("/", LocalSite::serve);
			server.start();
			Runtime.getRuntime().addShutdownHook(new Thread(() -> server.stop(0)));
		} catch (IOException e) {
			throw new UncheckedIOException("Could not start the practice site", e);
		}
	}

	private static void serve(HttpExchange exchange) throws IOException {
		String path = exchange.getRequestURI().getPath();
		if (path.equals("/")) {
			path = "/index.html";
		}
		if (path.contains("..")) {
			send(exchange, 400, "text/plain", "Bad path".getBytes());
			return;
		}
		try (InputStream in = LocalSite.class.getResourceAsStream("/site" + path)) {
			if (in == null) {
				send(exchange, 404, "text/plain", ("Not found: " + path).getBytes());
				return;
			}
			String extension = path.substring(path.lastIndexOf('.') + 1);
			if (path.startsWith("/downloads/")) {
				// Tells the browser to save the file instead of showing it.
				exchange.getResponseHeaders().add("Content-Disposition",
						"attachment; filename=\"" + path.substring(path.lastIndexOf('/') + 1) + "\"");
			}
			send(exchange, 200, TYPES.getOrDefault(extension, "application/octet-stream"), in.readAllBytes());
		}
	}

	private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
		exchange.getResponseHeaders().add("Content-Type", type);
		exchange.sendResponseHeaders(status, body.length);
		try (OutputStream out = exchange.getResponseBody()) {
			out.write(body);
		}
	}
}
