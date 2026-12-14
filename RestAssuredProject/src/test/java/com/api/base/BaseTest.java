package com.api.base;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeSuite;

import com.api.config.ConfigManager;
import com.api.endpoints.LoginApi;
import com.api.endpoints.UserApi;

import io.restassured.RestAssured;

/**
 * Parent class of every test class.
 *
 * Holds the one-time setup (logging, environment banner) and creates the API clients,
 * so individual tests contain only the scenario they check.
 */
public abstract class BaseTest {

	protected final Logger log = LoggerFactory.getLogger(getClass());

	protected UserApi userApi;
	protected LoginApi loginApi;

	@BeforeSuite(alwaysRun = true)
	public void globalSetup() {
		// Print the full request and response only when a check fails, so passing runs stay quiet.
		RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
		log.info("Running against env='{}' baseUri='{}{}'",
				ConfigManager.env(), ConfigManager.get("base.uri"), ConfigManager.get("base.path"));
	}

	@BeforeClass(alwaysRun = true)
	public void createApiClients() {
		userApi = new UserApi();
		loginApi =new LoginApi();
	}
	
	
}
