package tests;

import static io.restassured.RestAssured.*;
import static io.restassured.RestAssured.given;

import org.json.JSONObject;
import org.testng.annotations.Test;

import io.restassured.http.ContentType;

public class PutPatchDelete {
	@Test
	public void testPut() {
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
put("/users/2").
then().
statusCode(200)
. log().all();
	}



@Test
public void testPatch() {
/*Map<String,Object>map =new HashMap<String,Object>();//*/
JSONObject request=new JSONObject();
request.put("first_name","Lindsay");
request.put("last_name","Ferguson");

System.out.println(request.toString());
baseURI = "https://reqres.in";
given().
contentType(ContentType.JSON).
body(request.toString()).
when().
patch("/api/users/2").
then().
statusCode(200)
. log().all();
}



@Test
public void testDelete() {
/*Map<String,Object>map =new HashMap<String,Object>();//*/
	baseURI = "https://reqres.in";
	
when().
 delete("/api/users/2").
then().
statusCode(204)
. log().all();
}




}
