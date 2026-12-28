package io.github.logeshlodi.testng.support;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.util.Map;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import io.github.logeshlodi.testng.config.Settings;

/**
 * A tiny web server, started inside the test JVM, that serves the practice pages in
 * {@code src/test/resources/site}.
 *
 * <p>Why: public demo sites change or disappear (leafground's old pages, the Crystal Cruises
 * calendar and CrossBrowserTesting all went away), and then every example fails for a reason
 * that has nothing to do with Selenium. The pages here are small copies of the live practice
 * pages the examples use (one folder per site, for example {@code theinternet/} for
 * the-internet.herokuapp.com), so the fast CI checks can run every example offline with
 * {@code PRACTICE_SITE=local} (see {@link Site}). Enterprises do the same with test environments
 * they control.
 *
 * <p>Like most web servers, {@code /theinternet/windows/new} is answered with
 * {@code windows/new.html} when there is no file without the extension, so links copied from the
 * live pages keep working. Files in a {@code downloads} or {@code files} folder are sent as
 * attachments, so the browser saves them.
 *
 * <p>Pages in a {@code basic_auth} file are only sent with the login {@code admin} / {@code admin}
 * (HTTP basic authentication), as on the-internet.herokuapp.com/basic_auth; without it the server
 * answers 401 and asks the browser for a login.
 *
 * <p>It uses the JDK's built-in {@link HttpServer}, so no extra library is needed.
 *
 * <p>Settings: {@code SITE_PORT} (default: any free port) and {@code SITE_HOST}, the name the
 * browser uses to reach this machine (default {@code localhost}; use {@code host.docker.internal}
 * when the browser runs in Docker without host networking).
 */
public final class LocalSite {

	private static final Map<String, String> CONTENT_TYPES = Map.of(
			"html", "text/html; charset=utf-8",
			"css", "text/css; charset=utf-8",
			"txt", "text/plain; charset=utf-8",
			"pdf", "application/pdf",
			"svg", "image/svg+xml",
			"jpg", "image/jpeg",
			"png", "image/png");

	/** "admin:admin" in Base64: the demo login the-internet.herokuapp.com/basic_auth prints. */
	private static final String BASIC_AUTH = "Basic YWRtaW46YWRtaW4=";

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
		if (path.endsWith("/")) {
			path = path + "index.html";
		}
		if (!path.substring(path.lastIndexOf('/')).contains(".")
				&& LocalSite.class.getResource("/site" + path + ".html") != null) {
			path = path + ".html"; // "/theinternet/windows/new" -> "/theinternet/windows/new.html"
		}
		if (path.contains("basic_auth") && !BASIC_AUTH.equals(exchange.getRequestHeaders().getFirst("Authorization"))) {
			// Dec 2026: the copy of the-internet's basic_auth page asks for its demo login, like the live site.
			exchange.getResponseHeaders().add("WWW-Authenticate", "Basic realm=\"Restricted Area\"");
			send(exchange, 401, "text/plain", "Not authorized".getBytes());
			return;
		}
		try (InputStream pageStream = LocalSite.class.getResourceAsStream("/site" + path)) {
			if (pageStream == null) {
				send(exchange, 404, "text/plain", ("Not found: " + path).getBytes());
				return;
			}
			String extension = path.substring(path.lastIndexOf('.') + 1);
			if ((path.contains("/downloads/") || path.contains("/files/")) && !extension.equals("html")) {
				// Tells the browser to save the file instead of showing it.
				exchange.getResponseHeaders().add("Content-Disposition",
						"attachment; filename=\"" + path.substring(path.lastIndexOf('/') + 1) + "\"");
			}
			send(exchange, 200, CONTENT_TYPES.getOrDefault(extension, "application/octet-stream"), pageStream.readAllBytes());
		}
	}

	private static void send(HttpExchange exchange, int status, String type, byte[] body) throws IOException {
		exchange.getResponseHeaders().add("Content-Type", type);
		exchange.sendResponseHeaders(status, body.length);
		try (OutputStream responseBody = exchange.getResponseBody()) {
			responseBody.write(body);
		}
	}
}
