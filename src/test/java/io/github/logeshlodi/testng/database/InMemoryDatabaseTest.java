package io.github.logeshlodi.testng.database;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * Database testing without a real database server: an in-memory H2 database stands in for MySQL.
 *
 * <p>Why: a test that needs a shared database breaks when someone else changes the data or the
 * server is down. An in-memory database is created per run and thrown away afterwards (test
 * isolation). For production-like checks, Testcontainers starts a real MySQL in Docker.
 */
public class InMemoryDatabaseTest {

	private Connection connection;

	@BeforeClass
	public void createSchema() throws Exception {
		connection = DriverManager.getConnection("jdbc:h2:mem:crm;MODE=MySQL;DB_CLOSE_DELAY=-1");
		try (Statement statement = connection.createStatement()) {
			statement.execute("CREATE TABLE PERSON (PARTY_ID VARCHAR(20) PRIMARY KEY, FIRST_NAME VARCHAR(50), LAST_NAME VARCHAR(50))");
			statement.execute("INSERT INTO PERSON VALUES ('10123', 'Gopi', 'J')");
		}
	}

	@Test
	public void findsTheLeadById() throws Exception {
		try (PreparedStatement statement = connection.prepareStatement("SELECT FIRST_NAME, LAST_NAME FROM PERSON WHERE PARTY_ID = ?")) {
			statement.setString(1, "10123");
			try (ResultSet resultSet = statement.executeQuery()) {
				assertThat(resultSet.next()).isTrue();
				assertThat(resultSet.getString("FIRST_NAME")).isEqualTo("Gopi");
			}
		}
	}

	@Test
	public void preparedStatementBlocksSqlInjection() throws Exception {
		// With string concatenation this input would return every row.
		String injectionInput = "0 OR 1=1";
		try (PreparedStatement statement = connection.prepareStatement("SELECT COUNT(*) FROM PERSON WHERE PARTY_ID = ?")) {
			statement.setString(1, injectionInput);
			try (ResultSet resultSet = statement.executeQuery()) {
				resultSet.next();
				assertThat(resultSet.getInt(1)).isZero();
			}
		}
	}

	@AfterClass(alwaysRun = true)
	public void close() throws Exception {
		connection.close();
	}
}
