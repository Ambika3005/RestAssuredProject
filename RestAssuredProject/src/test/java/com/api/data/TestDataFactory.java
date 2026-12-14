package com.api.data;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.api.models.UserRequest;

/**
 * Creates fresh test data for each run.
 *
 * Unique values (a random suffix) mean tests don't depend on each other or on leftovers from
 * a previous run, and the same test can run repeatedly or in parallel.
 * (Libraries such as Java Faker or Datafaker do the same with more realistic values.)
 */
public final class TestDataFactory {

	private static final List<String> FIRST_NAMES = List.of("Lindsay", "Michael", "Tobias", "Byron", "George", "Rachel");
	private static final List<String> JOBS = List.of("QA Engineer", "SDET", "Developer", "Product Owner", "DevOps Engineer");

	private TestDataFactory() {
	}

	public static UserRequest randomUser() {
		return UserRequest.builder()
				.name(pick(FIRST_NAMES) + "-" + ThreadLocalRandom.current().nextInt(1000, 9999))
				.job(pick(JOBS))
				.build();
	}

	public static UserRequest jobOnly(String job) {
		return UserRequest.builder().job(job).build();
	}

	private static String pick(List<String> values) {
		return values.get(ThreadLocalRandom.current().nextInt(values.size()));
	}
	
	
}
