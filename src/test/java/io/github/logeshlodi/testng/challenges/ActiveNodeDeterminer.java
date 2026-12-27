package io.github.logeshlodi.testng.challenges;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.openqa.selenium.json.Json;
import org.openqa.selenium.remote.SessionId;

/**
 * Finds the Grid node that runs a session, with Apache HttpClient 5 (classic API).
 *
 * <p>Second approach to the same question {@link GridNodeLookupTest} answers. {@code GridNodeLookupTest} uses the
 * JDK's own {@code java.net.http.HttpClient}; this class keeps the shape of the laptop version
 * (an {@code ActiveNodeDeterminer} that returns a {@link GridNode} POJO, built on Apache
 * HttpClient 5 with try-with-resources), so you can compare the two clients side by side.
 *
 * <p>What changed from the laptop version and why:
 * <ul>
 *   <li>Grid 3's {@code /grid/api/testsession?session=...} endpoint (which returned a
 *       {@code proxyId}) is gone in Grid 4. This version asks Grid 4's GraphQL endpoint for the
 *       session's {@code nodeUri}.</li>
 *   <li>Gson is no longer shipped with Selenium, so the JSON is read with Selenium's own
 *       {@link Json}.</li>
 *   <li>{@code client.execute(request)} returning a {@code CloseableHttpResponse} is deprecated in
 *       HttpClient 5; a response handler reads the body and the client closes the response for you.
 *       {@code EntityUtils.toString} and {@code BasicHttpClientResponseHandler} are deprecated too
 *       (HttpClient 5.7), so the handler reads the body stream itself.</li>
 *   <li>The Grid address is passed in (from {@code GRID_URL}) instead of a fixed LAN IP and port.</li>
 * </ul>
 */
public class ActiveNodeDeterminer {

	private static final Logger LOGGER = Logger.getLogger(ActiveNodeDeterminer.class.getCanonicalName());

	private final String gridUrl;

	/**
	 * @param gridUrl the Grid address, for example {@code http://localhost:4444}
	 *                ({@code /wd/hub} at the end is allowed and ignored)
	 */
	public ActiveNodeDeterminer(String gridUrl) {
		this.gridUrl = gridUrl.replaceAll("/wd/hub/?$", "").replaceAll("/$", "");
	}

	/**
	 * @param sessionId a valid session on this Grid
	 * @return the node the session was routed to
	 */
	@SuppressWarnings("unchecked")
	public GridNode getNodeInfoForSession(SessionId sessionId) {
		String query = "{ session (id: \"" + sessionId + "\") { nodeUri } }";
		HttpPost request = new HttpPost(gridUrl + "/graphql");
		request.setEntity(new StringEntity(new Json().toJson(Map.of("query", query)), ContentType.APPLICATION_JSON));

		try (CloseableHttpClient client = HttpClients.createDefault()) {
			String response = client.execute(request, httpResponse -> {
				if (httpResponse.getCode() >= 300) {
					throw new IOException("Grid answered HTTP " + httpResponse.getCode() + " " + httpResponse.getReasonPhrase());
				}
				try (InputStream body = httpResponse.getEntity().getContent()) {
					return new String(body.readAllBytes(), StandardCharsets.UTF_8);
				}
			});

			Map<String, Object> json = new Json().toType(response, Map.class);
			Map<String, Object> data = (Map<String, Object>) json.get("data");
			Map<String, Object> session = data == null ? null : (Map<String, Object>) data.get("session");
			if (session == null || session.get("nodeUri") == null) {
				throw new IllegalStateException(
						"Grid did not know session " + sessionId + ": " + json.getOrDefault("errors", List.of()));
			}

			URI nodeUri = URI.create(String.valueOf(session.get("nodeUri")));
			GridNode node = new GridNode(nodeUri.getHost(), nodeUri.getPort());
			LOGGER.info("Session " + sessionId + " routed to: " + node);
			return node;
		} catch (Exception e) {
			throw new RuntimeException("Failed to acquire remote webdriver node and port info. Root cause: "
					+ e.getMessage(), e);
		}
	}

	/** A simple POJO that represents a node in the Selenium Grid. */
	public static class GridNode {
		private final String nodeIp;
		private final int nodePort;

		public GridNode(String nodeIp, int nodePort) {
			this.nodeIp = nodeIp;
			this.nodePort = nodePort;
		}

		public String getNodeIp() {
			return nodeIp;
		}

		public int getNodePort() {
			return nodePort;
		}

		@Override
		public String toString() {
			return "GridNode [IP='" + nodeIp + "', Port=" + nodePort + "]";
		}
	}
}
