package io.github.logeshlodi.testng.basics;

import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;

/**
 * Retries a failed test up to {@value #MAX_RETRIES} more times.
 *
 * <p>Enterprise view: retries hide real problems if overused. Use them for known environment noise
 * (a slow Grid node), keep the limit low, and track which tests needed a retry. TestNG reports the
 * failed attempts as skipped and only the last attempt as passed or failed.
 *
 * <p>TestNG creates one analyzer per test method, so the counter is per method.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

	static final int MAX_RETRIES = 2;
	private int retryCount = 0;

	@Override
	public boolean retry(ITestResult result) {
		if (retryCount < MAX_RETRIES) {
			retryCount++;
			System.out.println("Retrying " + result.getName() + " (retry " + retryCount + " of " + MAX_RETRIES + ")");
			return true;
		}
		return false;
	}
}
