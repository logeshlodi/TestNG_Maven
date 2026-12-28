package io.github.logeshlodi.testng.basics;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import org.testng.IInvokedMethod;
import org.testng.IInvokedMethodListener;
import org.testng.IMethodInstance;
import org.testng.IMethodInterceptor;
import org.testng.ISuite;
import org.testng.ISuiteListener;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/**
 * Three more TestNG listener types, attached with {@code @Listeners} (a suite file can list them in
 * {@code <listeners>} instead; either way TestNG uses them for the whole suite):
 * <ul>
 *   <li>{@link ISuiteListener}: before and after the whole suite (start a server, send a report).</li>
 *   <li>{@link IInvokedMethodListener}: around every method TestNG calls, tests and configuration
 *       methods alike (timing, logging).</li>
 *   <li>{@link IMethodInterceptor}: changes the order (or the list) of tests before they run. This
 *       one puts the tests of this class in order of name length, shortest first.</li>
 * </ul>
 * {@link LoggingTestListener} shows {@code ITestListener}, and {@code RetryAnnotationTransformer}
 * an annotation transformer.
 *
 * <p>Dec 2026: new example (coverage round).
 */
@Listeners({ ListenersAndInterceptorTest.SuiteAndMethodListener.class,
		ListenersAndInterceptorTest.ShortestNameFirstInterceptor.class })
public class ListenersAndInterceptorTest {

	/** Names of the tests of this class, in the order they ran (written by {@link SuiteAndMethodListener}). */
	static final List<String> RAN = Collections.synchronizedList(new ArrayList<>());
	static volatile String suiteStarted;

	@Test
	public void go() {
		assertThat(suiteStarted).as("ISuiteListener.onStart ran first").isNotNull();
	}

	@Test
	public void walk() {
		assertThat(RAN).contains("go");
	}

	@Test
	public void run() {
		assertThat(RAN).contains("go");
	}

	@Test
	public void orderFollowsTheInterceptor() {
		assertThat(RAN).containsExactly("go", "run", "walk", "orderFollowsTheInterceptor");
	}

	/** Records the suite start and every test method of this class that runs. */
	public static class SuiteAndMethodListener implements ISuiteListener, IInvokedMethodListener {

		@Override
		public void onStart(ISuite suite) {
			suiteStarted = suite.getName();
		}

		@Override
		public void beforeInvocation(IInvokedMethod method, ITestResult result) {
			if (method.isTestMethod() && method.getTestMethod().getRealClass() == ListenersAndInterceptorTest.class) {
				RAN.add(method.getTestMethod().getMethodName());
			}
		}
	}

	/** Shortest test name first, for the tests of this class only; other classes keep their order. */
	public static class ShortestNameFirstInterceptor implements IMethodInterceptor {

		@Override
		public List<IMethodInstance> intercept(List<IMethodInstance> methods, ITestContext context) {
			List<IMethodInstance> ours = new ArrayList<>();
			List<IMethodInstance> others = new ArrayList<>();
			for (IMethodInstance method : methods) {
				(method.getMethod().getRealClass() == ListenersAndInterceptorTest.class ? ours : others).add(method);
			}
			ours.sort(Comparator.comparingInt(method -> method.getMethod().getMethodName().length()));
			others.addAll(ours);
			return others;
		}
	}
}
