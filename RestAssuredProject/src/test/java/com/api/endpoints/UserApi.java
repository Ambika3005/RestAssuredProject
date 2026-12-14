package com.api.endpoints;

import static io.restassured.RestAssured.given;

import com.api.models.UserRequest;
import com.api.specs.SpecFactory;
import com.api.utils.RateLimitHandler;

import io.restassured.response.Response;

/**
 * Client for the /users resource: one method per API operation.
 *
 * Tests call userApi.createUser(user) instead of repeating given()/when()/post() everywhere.
 * Methods return the raw Response so each test decides what to assert, including negative cases.
 * This is the API version of the Page Object Model (often called the Service Object Model).
 * Every call goes through RateLimitHandler, so a 429 from the server is waited out and resent.
 */
public class UserApi {

	public Response getUser(int id) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.pathParam("id", id)
			.when()
				.get(Routes.USER_BY_ID));
	}

	public Response listUsers(int page) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.queryParam("page", page)
			.when()
				.get(Routes.USERS));
	}

	public Response createUser(UserRequest user) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.body(user)                      // serialized to JSON by Jackson
			.when()
				.post(Routes.USERS));
	}

	public Response updateUser(int id, UserRequest user) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.pathParam("id", id)
				.body(user)
			.when()
				.put(Routes.USER_BY_ID));
	}

	public Response patchUser(int id, UserRequest partialUser) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.pathParam("id", id)
				.body(partialUser)
			.when()
				.patch(Routes.USER_BY_ID));
	}

	public Response deleteUser(int id) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.pathParam("id", id)
			.when()
				.delete(Routes.USER_BY_ID));
	}
}
