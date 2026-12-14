package com.api.listeners;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * Hooks into TestNG's test lifecycle to log each test's start, result and duration,
 * plus a summary at the end. Registered in testng.xml, so no test class has to remember it.
 *
 * This is also where a report (ExtentReports, Allure) would be fed in a larger framework.
 */
public class TestListener implements ITestListener {

	private static final Logger LOG = LoggerFactory.getLogger(TestListener.class);

	@Override
	public void onTestStart(ITestResult result) {
		LOG.info("START  {}", name(result));
	}

	@Override
	public void onTestSuccess(ITestResult result) {
		LOG.info("PASS   {} ({} ms)", name(result), duration(result));
	}

	@Override
	public void onTestFailure(ITestResult result) {
		LOG.error("FAIL   {} ({} ms): {}", name(result), duration(result), result.getThrowable().getMessage());
	}

	@Override
	public void onTestSkipped(ITestResult result) {
		// a test that is about to be retried is reported as skipped first
		String reason = result.getThrowable() == null ? "" : ": " + result.getThrowable().getMessage();
		LOG.warn("SKIP   {}{}", name(result), reason);
	}

	@Override
	public void onFinish(ITestContext context) {
		LOG.info("SUMMARY [{}] passed={} failed={} skipped={}", context.getName(),
				context.getPassedTests().size(), context.getFailedTests().size(), context.getSkippedTests().size());
	}

	private static String name(ITestResult result) {
		String params = result.getParameters().length == 0 ? "" : java.util.Arrays.toString(result.getParameters());
		return result.getTestClass().getRealClass().getSimpleName() + "." + result.getMethod().getMethodName() + params;
	}

	private static long duration(ITestResult result) {
		return result.getEndMillis() - result.getStartMillis();
	}
}
