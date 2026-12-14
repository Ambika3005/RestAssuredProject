package com.api.specs;

import static org.hamcrest.Matchers.lessThan;

import java.util.concurrent.TimeUnit;

import com.api.config.ConfigManager;
import com.api.config.FrameworkConstants;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;

/**
 * Builds the reusable request and response specifications.
 *
 * Every API call shares the same base URI, headers and logging, and every response
 * shares the same baseline checks. Defining them once here means a change (new header,
 * new host) is made in one place instead of in every test.
 */
public final class SpecFactory {

	private SpecFactory() {
	}

	/** Common settings for every request: where to send it and which headers to add. */
	public static RequestSpecification requestSpec() {
		RequestSpecBuilder builder = new RequestSpecBuilder()
				.setBaseUri(ConfigManager.get("base.uri"))
				.setBasePath(ConfigManager.get("base.path"))
				.setContentType(ContentType.JSON)
				.setAccept(ContentType.JSON)
				.addHeader(FrameworkConstants.USER_AGENT_HEADER, ConfigManager.get("user.agent", "rest-assured-framework")
						
				
						);

		String apiKey = ConfigManager.get("api.key", "");
		if (!apiKey.isBlank()) {
			builder.addHeader(FrameworkConstants.API_KEY_HEADER, apiKey);
			builder.addHeader("name", "test");
		}
		// Attach every request and response (headers, body, status) to the Allure report
		builder.addFilter(new AllureRestAssured());
		if (ConfigManager.getBoolean("log.all")) {
			builder.log(LogDetail.ALL);
		}
		return builder.build();
	}

	/** Baseline checks for every response: expected status code and a response-time budget. */
	public static ResponseSpecification responseSpec(int expectedStatus) {
		return new ResponseSpecBuilder()
				.expectStatusCode(expectedStatus)
				.expectResponseTime(lessThan(ConfigManager.getLong("response.time.max.ms")), TimeUnit.MILLISECONDS)
				.build();
	}

	/** Baseline checks plus a JSON content type, for responses that carry a body. */
	public static ResponseSpecification jsonResponseSpec(int expectedStatus) {
		return new ResponseSpecBuilder()
				.addResponseSpecification(responseSpec(expectedStatus))
				.expectContentType(ContentType.JSON)
				.build();
	}
}
