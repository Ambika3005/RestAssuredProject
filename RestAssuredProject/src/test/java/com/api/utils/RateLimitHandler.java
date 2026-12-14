package com.api.utils;

import java.util.function.Supplier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.SkipException;

import com.api.config.ConfigManager;

import io.restassured.response.Response;

/**
 * Resends a request when the server answers 429 Too Many Requests.
 *
 * Shared test APIs limit how often you may call them. reqres.in, for example, allows
 * 20 requests per minute, and only 40 per day for anonymous scripted clients.
 *
 * - Short-term limit: the server sends Retry-After or RateLimit-Reset (seconds). We wait that
 *   long and resend, so the limit slows the suite down instead of failing it.
 * - Daily quota used up: X-RateLimit-Remaining is 0 and there is no short wait to honour.
 *   Retrying would only burn more calls. We remember this for the rest of the run and throw a
 *   TestNG SkipException, so this test and every later API test is reported as SKIPPED
 *   (blocked by the environment) instead of FAILED, and no further requests are sent.
 *
 * Unlike RetryAnalyzer (which re-runs a whole test after any failure), this only reacts to 429
 * and only resends the single request.
 */
public final class RateLimitHandler {

	private static final Logger LOG = LoggerFactory.getLogger(RateLimitHandler.class);
	private static final int TOO_MANY_REQUESTS = 429;
	private static final long DEFAULT_WAIT_SECONDS = 5;

	private RateLimitHandler() {
	}

	/** Set once the quota is used up; every later request is skipped without calling the API. */
	private static volatile String quotaMessage;

	public static Response send(Supplier<Response> request) {
		if (quotaMessage != null) {
			throw new SkipException(quotaMessage);
		}
		int maxRetries = ConfigManager.getInt("rate.limit.retries");
		Response response = request.get();
		for (int attempt = 1; response.statusCode() == TOO_MANY_REQUESTS; attempt++) {
			if (quotaExhausted(response)) {
				markQuotaExhausted(response);
			}
			if (attempt > maxRetries) {
				break;
			}
			long waitSeconds = waitSeconds(response);
			LOG.warn("429 Too Many Requests: waiting {} s before resend {} of {}", waitSeconds, attempt, maxRetries);
			sleep(waitSeconds);
			response = request.get();
		}
		return response;
	}

	/** True after the API reported that its request quota is used up for this run. */
	public static boolean isQuotaExhausted() {
		return quotaMessage != null;
	}

	private static void markQuotaExhausted(Response response) {
		quotaMessage = "API request quota is used up (429, X-RateLimit-Remaining=0, resets at epoch "
				+ response.getHeader("X-RateLimit-Reset")
				+ "). Skipping the remaining API tests. Set api.key or wait for the reset.";
		LOG.error(quotaMessage);
		throw new SkipException(quotaMessage);
	}

	/** True when the server gives no short wait hint and reports zero requests left. */
	private static boolean quotaExhausted(Response response) {
		return shortWaitHint(response) == null && "0".equals(trim(response.getHeader("X-RateLimit-Remaining")));
	}

	/** Seconds to wait, from Retry-After or RateLimit-Reset, capped by rate.limit.max.wait.seconds. */
	private static long waitSeconds(Response response) {
		long cap = ConfigManager.getLong("rate.limit.max.wait.seconds");
		Long hint = shortWaitHint(response);
		long seconds = hint == null ? DEFAULT_WAIT_SECONDS : hint;
		return Math.max(1, Math.min(seconds, cap));
	}

	private static Long shortWaitHint(Response response) {
		for (String header : new String[] { "Retry-After", "RateLimit-Reset" }) {
			String value = trim(response.getHeader(header));
			if (value != null && value.matches("\\d+")) {
				return Long.parseLong(value);
			}
		}
		return null;
	}

	private static String trim(String value) {
		return value == null ? null : value.trim();
	}

	private static void sleep(long seconds) {
		try {
			Thread.sleep(seconds * 1000);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Interrupted while waiting for the rate limit to reset", e);
		}
	}
}
