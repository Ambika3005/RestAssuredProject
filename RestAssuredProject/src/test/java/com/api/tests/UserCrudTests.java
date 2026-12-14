package com.api.tests;

import static com.api.config.FrameworkConstants.NEGATIVE;
import static com.api.config.FrameworkConstants.REGRESSION;
import static com.api.config.FrameworkConstants.SMOKE;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyOrNullString;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.api.base.BaseTest;
import com.api.data.TestDataFactory;
import com.api.models.SingleUserResponse;
import com.api.models.UserData;
import com.api.models.UserListResponse;
import com.api.models.UserRequest;
import com.api.models.UserResponse;
import com.api.specs.SpecFactory;

import io.restassured.response.Response;

/**
 * Functional tests for /users: one test per operation (create, read, update, delete)
 * plus a negative case. Each test follows Arrange / Act / Assert:
 * build the data, call the API through UserApi, then check status and body.
 */
public class UserCrudTests extends BaseTest {

	@Test(groups = { SMOKE, REGRESSION }, description = "GET /users/{id} returns the requested user")
	public void getSingleUserReturnsUser() {
		Response response = userApi.getUser(2);

		response.then().spec(SpecFactory.jsonResponseSpec(200));
		UserData user = response.as(SingleUserResponse.class).getData();
		Assert.assertEquals(user.getId(), 2);
		Assert.assertEquals(user.getEmail(), "janet.weaver@reqres.in");
		Assert.assertEquals(user.getFirstName(), "Janet");
	}

	@Test(groups = { REGRESSION }, description = "GET /users?page=2 returns the second page of users")
	public void listUsersReturnsRequestedPage() {
		Response response = userApi.listUsers(2);

		response.then().spec(SpecFactory.jsonResponseSpec(200));
		UserListResponse page = response.as(UserListResponse.class);
		Assert.assertEquals(page.getPage(), 2);
		Assert.assertEquals(page.getData().size(), page.getPerPage());
		assertThat(page.getData().stream().map(UserData::getFirstName).toList(), hasItems("Michael", "Lindsay"));
		assertThat(page.getData().stream().map(UserData::getId).toList(), everyItem(greaterThan(0)));
	}

	@Test(groups = { SMOKE, REGRESSION }, description = "POST /users creates a user and echoes it back")
	public void createUserReturnsCreatedUser() {
		UserRequest newUser = TestDataFactory.randomUser();

		Response response = userApi.createUser(newUser);

		response.then().spec(SpecFactory.jsonResponseSpec(201));
		UserResponse created = response.as(UserResponse.class);
		Assert.assertEquals(created.getName(), newUser.getName());
		Assert.assertEquals(created.getJob(), newUser.getJob());
		assertThat(created.getId(), not(emptyOrNullString()));
		assertThat(created.getCreatedAt(), not(emptyOrNullString()));
	}

	@Test(groups = { REGRESSION }, description = "PUT /users/{id} replaces the user")
	public void updateUserReplacesFields() {
		UserRequest update = TestDataFactory.randomUser();

		Response response = userApi.updateUser(2, update);

		response.then().spec(SpecFactory.jsonResponseSpec(200));
		UserResponse updated = response.as(UserResponse.class);
		Assert.assertEquals(updated.getName(), update.getName());
		Assert.assertEquals(updated.getJob(), update.getJob());
		assertThat(updated.getUpdatedAt(), not(emptyOrNullString()));
	}

	@Test(groups = { REGRESSION }, description = "PATCH /users/{id} changes only the fields sent")
	public void patchUserUpdatesOnlyJob() {
		UserRequest partial = TestDataFactory.jobOnly("Automation Architect");

		Response response = userApi.patchUser(2, partial);

		response.then().spec(SpecFactory.jsonResponseSpec(200));
		UserResponse patched = response.as(UserResponse.class);
		Assert.assertEquals(patched.getJob(), "Automation Architect");
		Assert.assertNull(patched.getName(), "PATCH should not send or echo a name");
		assertThat(patched.getUpdatedAt(), not(emptyOrNullString()));
	}

	@Test(groups = { REGRESSION }, description = "DELETE /users/{id} returns 204 with no body")
	public void deleteUserReturnsNoContent() {
		Response response = userApi.deleteUser(2);

		response.then().spec(SpecFactory.responseSpec(204));
		Assert.assertTrue(response.asString().isEmpty(), "204 response should have no body");
	}

	@Test(groups = { REGRESSION, NEGATIVE }, description = "GET /users/{id} for an unknown id returns 404")
	public void getUnknownUserReturnsNotFound() {
		Response response = userApi.getUser(23);

		response.then().spec(SpecFactory.responseSpec(404));
	}
}
