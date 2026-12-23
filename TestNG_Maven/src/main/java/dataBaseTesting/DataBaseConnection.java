package dataBaseTesting;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import config.Settings;

/**
 * Checks in the database that a lead created through the UI was saved.
 *
 * <p>What changed and why:
 * <ul>
 *   <li>The database address, user and password come from {@code DB_URL}, {@code DB_USER} and
 *       {@code DB_PASSWORD} (see {@link Settings}) instead of being typed into the code.</li>
 *   <li>{@link PreparedStatement} replaces string concatenation. Gluing input into SQL is how SQL
 *       injection happens, and interviewers ask about it.</li>
 *   <li>try-with-resources closes the connection even when a query fails.</li>
 *   <li>{@code Class.forName(...)} is gone: JDBC 4 drivers register themselves.</li>
 * </ul>
 */
public class DataBaseConnection {

	public void database(String partyId) {
		String url = Settings.get("DB_URL");
		String user = Settings.get("DB_USER");
		String password = Settings.get("DB_PASSWORD");
		if (url == null || user == null || password == null) {
			System.out.println("Set DB_URL, DB_USER and DB_PASSWORD to check the database.");
			return;
		}

		String sql = "SELECT FIRST_NAME, LAST_NAME FROM PERSON WHERE PARTY_ID = ?";
		try (Connection conn = DriverManager.getConnection(url, user, password);
				PreparedStatement stmt = conn.prepareStatement(sql)) {
			stmt.setString(1, partyId);
			try (ResultSet rs = stmt.executeQuery()) {
				while (rs.next()) {
					System.out.println("First Name: " + rs.getString("FIRST_NAME")
							+ " Last Name: " + rs.getString("LAST_NAME"));
				}
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Database check failed for party " + partyId, e);
		}
	}
}
