package com.api.tests;

import static com.api.config.FrameworkConstants.REGRESSION;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.base.BaseTest;
import com.api.data.DataProviders;
import com.api.models.UserRequest;
import com.api.models.UserResponse;
import com.api.specs.SpecFactory;

/**
 * Data-driven test: the same scenario runs once per entry in testdata/users.json.
 * Adding a case means adding a JSON line, not writing a new test method.
 */
public class UserDataDrivenTests extends BaseTest {

	@Test(groups = { REGRESSION }, dataProvider = "usersToCreate", dataProviderClass = DataProviders.class,
			description = "POST /users works for every user in testdata/users.json")
	public void createUserFromTestData(UserRequest user) {
		UserResponse created = userApi.createUser(user)
				.then().spec(SpecFactory.jsonResponseSpec(201))
				.extract().as(UserResponse.class);

		Assert.assertEquals(created.getName(), user.getName());
		Assert.assertEquals(created.getJob(), user.getJob());
	}
}
