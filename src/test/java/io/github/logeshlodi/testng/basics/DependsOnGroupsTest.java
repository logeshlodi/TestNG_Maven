package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;

import org.testng.ITestContext;
import org.testng.annotations.AfterGroups;
import org.testng.annotations.BeforeGroups;
import org.testng.annotations.Test;

/**
 * Groups beyond include and exclude:
 * <ul>
 *   <li>{@code @BeforeGroups} / {@code @AfterGroups} run once around all tests of a group (open a
 *       connection, close it).</li>
 *   <li>{@code dependsOnGroups} waits for a whole group, and skips the test if any test in it
 *       failed. {@link DependsOnMethodsTest} shows {@code dependsOnMethods}.</li>
 *   <li>{@link ITestContext} attributes pass a value from one test to another inside a
 *       {@code <test>} block, for example an id created by one test and used by the next.</li>
 * </ul>
 *
 * <p>Dec 2026: new example (coverage round).
 */
public class DependsOnGroupsTest {

	private final List<String> steps = new ArrayList<>();

	@BeforeGroups("database")
	public void openConnection() {
		steps.add("open");
	}

	@Test(groups = "database")
	public void createTable() {
		steps.add("create table");
	}

	@Test(groups = "database", dependsOnMethods = "createTable")
	public void insertRow(ITestContext context) {
		steps.add("insert row");
		context.setAttribute("orderId", "ORD-1001");   // shared with later tests in this <test>
	}

	@AfterGroups("database")
	public void closeConnection() {
		steps.add("close");
	}

	@Test(dependsOnGroups = "database")
	public void reportRunsAfterTheWholeGroup(ITestContext context) {
		assertThat(steps).startsWith("open").contains("create table", "insert row");
		assertThat(steps.indexOf("create table")).isLessThan(steps.indexOf("insert row"));
		assertThat(context.getAttribute("orderId")).isEqualTo("ORD-1001");
	}
}
