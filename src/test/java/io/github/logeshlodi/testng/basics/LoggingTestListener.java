package io.github.logeshlodi.testng.basics;

import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * A TestNG listener: code that reacts to test events (start, pass, fail, skip) without touching the
 * tests. Register it in a suite ({@code <listeners>}), with {@code @Listeners} on a class, or through
 * {@code META-INF/services/org.testng.ITestNGListener}. Real uses: screenshots on failure, logging,
 * reporting to a dashboard. See {@code support.ScreenshotOnFailureListener}.
 */
public class LoggingTestListener implements ITestListener {

	@Override
	public void onTestStart(ITestResult result) {
		System.out.println("Test is started");

	}

	@Override
	public void onTestSuccess(ITestResult result) {
		System.out.println("Test is passed");
	}

	@Override
	public void onTestFailure(ITestResult result) {
		System.out.println("Test is failed");

	}

	@Override
	public void onTestSkipped(ITestResult result) {
		System.out.println("Test is Skipped");	 

	}

	@Override
	public void onStart(ITestContext context) {
		System.out.println("Before Everything");

	}

	@Override
	public void onFinish(ITestContext context) {
		System.out.println("After Everything");

	}

}