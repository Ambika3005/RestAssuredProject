package tests;

import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import org.testng.annotations.Test;

public class JSONSchemavalidator {



	@Test
	public void testGet()
	{
		baseURI = "https://reqres.in/api";

		given().
		get("/users?page=2").
		then().
		assertThat().body(matchesJsonSchemaInClasspath("schema.json")).
		statusCode(200);
		/*body("data[1].first_name", equalTo("Lindsay")).
		body("data.first_name", hasItems("Lindsay", "Michael"));*/
	}
}
