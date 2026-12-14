package com.api.tests;

import static com.api.config.FrameworkConstants.REGRESSION;
import static com.api.config.FrameworkConstants.SMOKE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.not;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.base.BaseTest;
import com.api.models.LoginErrorResponse;
import com.api.models.LoginRequest;
import com.api.models.LoginResponse;
import com.api.specs.SpecFactory;

import io.restassured.response.Response;

public class LoginTests extends BaseTest {
	
	

	@Test(groups = { SMOKE, REGRESSION }, description = "POST /Login test cases")
	public void loginReturnstoken() {
		LoginRequest login = new LoginRequest();
		login.setEmail("eve.holt@reqres.in");
		login.setPassword("cityslicka");

		Response response = loginApi.login(login);

		response.then().spec(SpecFactory.jsonResponseSpec(200));
		LoginResponse loginResponse = response.as(LoginResponse.class);
	
		assertThat(loginResponse.getToken(), not(emptyOrNullString()));
	}
	@Test(groups = { SMOKE, REGRESSION }, description = "POST /Login test cases")
	public void loginReturnsnottoken() {
		LoginRequest login = new LoginRequest();
		login.setEmail("eve.holt@reqr.in");
		login.setPassword("cityslicka");

		Response response = loginApi.login(login);

		response.then().spec(SpecFactory.jsonResponseSpec(400));
		LoginErrorResponse loginResponse = response.as(LoginErrorResponse.class);
	
		assertThat(loginResponse.getError(), not(emptyOrNullString()));
		Assert.assertEquals(loginResponse.getError(), "user not found");
	}
	@Test(groups = { SMOKE, REGRESSION }, description = "POST /Login test cases response time")
	public void loginReturnstokenin10seconds() {
		LoginRequest login = new LoginRequest();
		login.setEmail("eve.holt@reqres.in");
		login.setPassword("cityslicka");

		Response response = loginApi.login(login);

		response.then().spec(SpecFactory.responseSpec(200)); 
	}


}
