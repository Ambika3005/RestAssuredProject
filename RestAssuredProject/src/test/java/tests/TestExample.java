package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import static io.restassured.RestAssured.*;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import static org.hamcrest.Matchers.*;

import org.hamcrest.Matcher;

public class TestExample {
	@Test
	public void test_1()
	{
	
	Response response=RestAssured.get("https://reqres.in/api/users?page=2");
	System.out.println(response.getStatusCode());	
	
	System.out.println(response.getTime());
	
	System.out.println(response.getBody().asString());
	System.out.println(response.getStatusLine());
	System.out.println(response.getTime());
	System.out.println(response.getHeader("content-type"));
	int statuscode=response.getStatusCode();
	Assert.assertEquals(statuscode,200);
	}
@Test
	public void test_2()
	{
	 String baseURl = "https://reqres.in/api";
		
	 given().
		get("/users?page=2").then().statusCode(200);
		body("data.id[1]",equalTo(8));
	}
private void body(String string, Matcher<Integer> equalTo) {
	// TODO Auto-generated method stub ok
	
}
	
}
