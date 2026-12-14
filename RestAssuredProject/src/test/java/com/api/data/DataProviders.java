package com.api.data;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

import org.testng.annotations.DataProvider;

import com.api.config.FrameworkConstants;
import com.api.models.UserRequest;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * TestNG data providers for data-driven tests.
 *
 * Test data lives in src/test/resources/testdata/*.json, not in code, so testers can add
 * cases without touching Java. Each JSON entry becomes one run of the test.
 */
public final class DataProviders {

	// Jackson 3 (package tools.jackson), the same version REST Assured 7 uses
	private static final ObjectMapper MAPPER = JsonMapper.builder().build();

	private DataProviders() {
	}

	@DataProvider(name = "usersToCreate")
	public static Object[][] usersToCreate() {
		List<UserRequest> users = readJson("users.json", new TypeReference<List<UserRequest>>() { });
		return users.stream()
				.map(user -> new Object[] { user })
				.toArray(Object[][]::new);
	}

	private static <T> T readJson(String fileName, TypeReference<T> type) {
		String path = FrameworkConstants.TEST_DATA_DIR + fileName;
		try (InputStream in = DataProviders.class.getClassLoader().getResourceAsStream(path)) {
			if (in == null) {
				throw new IllegalStateException("Test data file not found on the classpath: " + path);
			}
			return MAPPER.readValue(in, type);
		} catch (IOException e) {
			throw new UncheckedIOException("Could not read test data " + path, e);
		}
	}
}
