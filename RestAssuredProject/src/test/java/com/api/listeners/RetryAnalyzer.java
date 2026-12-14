package com.api.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.IRetryAnalyzer;
import org.testng.ITestResult;
import org.testng.SkipException;

import com.api.config.ConfigManager;
import com.api.utils.RateLimitHandler;

/**
 * Re-runs a failed test up to retry.count times before reporting it as failed.
 *
 * API tests over a network can fail for reasons unrelated to the code (timeouts, a busy
 * shared test server). A small retry cuts that noise. Keep it low: retries hide real
 * flakiness if overused, so a test that needs them regularly should be fixed.
 *
 * It never retries a skipped test or a run whose API quota is used up: another attempt
 * would only spend a request that is certain to fail.
 */
public class RetryAnalyzer implements IRetryAnalyzer {

	private static final Logger LOG = LoggerFactory.getLogger(RetryAnalyzer.class);
	private static final int MAX_RETRIES = ConfigManager.getInt("retry.count");

	private int attempt = 0;

	@Override
	public boolean retry(ITestResult result) {
		if (RateLimitHandler.isQuotaExhausted() || result.getThrowable() instanceof SkipException) {
			return false;
		}
		if (attempt < MAX_RETRIES) {
			attempt++;
			LOG.warn("RETRY  {} (attempt {} of {})", result.getMethod().getMethodName(), attempt, MAX_RETRIES);
			return true;
		}
		return false;
	}
}
