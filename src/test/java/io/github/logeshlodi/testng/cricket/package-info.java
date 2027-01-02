/**
 * The worked example for beginners: a one-day chase scored ball by ball, tested with TestNG.
 *
 * <p>Read it with {@code docs/learning/worked-example-cricket.md} and run it with
 * {@code ./mvnw test -Dsuite=suites/cricket-worked-example.xml}. It shows one TestNG feature per
 * step: a {@code @DataProvider} fed from a CSV file ({@code testdata/cricket-batters.csv}),
 * {@code @BeforeMethod} for a fresh match in every test, groups ({@code smoke} and
 * {@code regression}) chosen in the suite XML, {@code dependsOnMethods}, and
 * {@code expectedExceptions}. The teams and players are made up.
 */
package io.github.logeshlodi.testng.cricket;
