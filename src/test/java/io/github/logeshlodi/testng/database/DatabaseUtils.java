package io.github.logeshlodi.testng.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import io.github.logeshlodi.testng.config.Settings;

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
public class DatabaseUtils {

	public void printPersonByPartyId(String partyId) {
		String dbUrl = Settings.get("DB_URL");
		String dbUser = Settings.get("DB_USER");
		String dbPassword = Settings.get("DB_PASSWORD");
		if (dbUrl == null || dbUser == null || dbPassword == null) {
			System.out.println("Set DB_URL, DB_USER and DB_PASSWORD to check the database.");
			return;
		}

		String personQuery = "SELECT FIRST_NAME, LAST_NAME FROM PERSON WHERE PARTY_ID = ?";
		try (Connection connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
				PreparedStatement statement = connection.prepareStatement(personQuery)) {
			statement.setString(1, partyId);
			try (ResultSet resultSet = statement.executeQuery()) {
				while (resultSet.next()) {
					System.out.println("First Name: " + resultSet.getString("FIRST_NAME")
							+ " Last Name: " + resultSet.getString("LAST_NAME"));
				}
			}
		} catch (SQLException e) {
			throw new IllegalStateException("Database check failed for party " + partyId, e);
		}
	}
}
