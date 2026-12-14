package com.api.endpoints;

import static io.restassured.RestAssured.given;

import com.api.models.LoginRequest;

import com.api.specs.SpecFactory;
import com.api.utils.RateLimitHandler;

import io.restassured.response.Response;

public class LoginApi {

	
	public Response login(LoginRequest login) {
		return RateLimitHandler.send(() -> given()
				.spec(SpecFactory.requestSpec())
				.body(login)                      // serialized to JSON by Jackson
			.when()
				.post(Routes.Login));
	}

}
