package com.api.config;

/**
 * Fixed values that never change between environments.
 * Anything that does change (URLs, keys, timeouts) belongs in the properties files instead.
 */
public final class FrameworkConstants {

	private FrameworkConstants() {
	}

	/** Classpath folder holding JSON schemas used for contract checks. */
	public static final String SCHEMA_DIR = "schemas/";

	/** Classpath folder holding external test data files. */
	public static final String TEST_DATA_DIR = "testdata/";

	public static final String API_KEY_HEADER = "x-api-key";
	public static final String USER_AGENT_HEADER = "User-Agent";

	/** TestNG group names, kept here so tests and suites can't drift apart through typos. */
	public static final String SMOKE = "smoke";
	public static final String REGRESSION = "regression";
	public static final String NEGATIVE = "negative";
	public static final String CONTRACT = "contract";
}
