package tests;

import org.json.JSONObject;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

import java.util.HashMap;
import java.util.Map;

public class GetAndPostExample {

	@Test
	public void testGet()
	{
		baseURI = "https://reqres.in/api";

		given().
		get("/users?page=2").
		then().
		statusCode(200).
		body("data[1].first_name", equalTo("Lindsay")).
		body("data.first_name", hasItems("Lindsay", "Michael"));
	}
/*	@Test
public void testPost() {
		
	/*Map<String,Object>map =new HashMap<String,Object>();
	map.put("first_name:","Lindsay");
    map.put("last_name:","Ferguson");
    System.out.println(map);
    JSONObject request =new JSONObject(map);
    System.out.println(request.toString());*/
    
	
@Test
	public void testPost() {
/*Map<String,Object>map =new HashMap<String,Object>();//*/
JSONObject request=new JSONObject();
request.put("first_name","Lindsay");
request.put("last_name","Ferguson");

System.out.println(request.toString());
baseURI = "https://reqres.in/api";
given().
contentType(ContentType.JSON).
body(request.toString()).
when().
post("/users").
then().
statusCode(201).
log().all();
	}
}
	