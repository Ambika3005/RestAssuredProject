package com.api.tests;

import static com.api.config.FrameworkConstants.CONTRACT;
import static com.api.config.FrameworkConstants.REGRESSION;
import static com.api.config.FrameworkConstants.SCHEMA_DIR;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

import org.testng.annotations.Test;

import com.api.base.BaseTest;
import com.api.data.TestDataFactory;
import com.api.specs.SpecFactory;

/**
 * Contract (schema) tests: check the *shape* of each response, i.e. required fields and
 * their types, against JSON schemas in src/test/resources/schemas.
 * They catch breaking changes such as a renamed or removed field, or a number that becomes
 * a string, which value-based tests can miss.
 */
public class UserContractTests extends BaseTest {

	@Test(groups = { CONTRACT, REGRESSION }, description = "GET /users/{id} matches single-user-schema.json")
	public void singleUserMatchesSchema() {
		userApi.getUser(2)
				.then().spec(SpecFactory.jsonResponseSpec(200))
				.body(matchesJsonSchemaInClasspath(SCHEMA_DIR + "single-user-schema.json"));
	}

	@Test(groups = { CONTRACT, REGRESSION }, description = "GET /users?page=1 matches users-list-schema.json")
	public void userListMatchesSchema() {
		userApi.listUsers(1)
				.then().spec(SpecFactory.jsonResponseSpec(200))
				.body(matchesJsonSchemaInClasspath(SCHEMA_DIR + "users-list-schema.json"));
	}

	@Test(groups = { CONTRACT, REGRESSION }, description = "POST /users matches user-response-schema.json")
	public void createdUserMatchesSchema() {
		userApi.createUser(TestDataFactory.randomUser())
				.then().spec(SpecFactory.jsonResponseSpec(201))
				.body(matchesJsonSchemaInClasspath(SCHEMA_DIR + "user-response-schema.json"));
	}
}
