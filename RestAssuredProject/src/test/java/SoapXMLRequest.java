import org.apache.commons.io.IOUtils;
import org.testng.annotations.Test;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;


import static io.restassured.RestAssured.baseURI;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
public class SoapXMLRequest {
	
	@Test
	public void validateSoapXML() throws IOException
	

	{
		
		File file =new File("./SoapRequest/Add.xml"); 
		
		if(file.exists())
			System.out.println(" >>File Exists");
		
		FileInputStream fileInputStream =new FileInputStream(file);
		String requestBody =IOUtils.toString(fileInputStream,"UTF-8");
		// The old Syracuse calculator (ecs.syr.edu/Calc.asmx) is gone; DNE Online offers the same Add operation (http only)
		RestAssured.baseURI="http://www.dneonline.com";

		given().
		contentType("text/xml; charset=utf-8").
		header("SOAPAction", "http://tempuri.org/Add").
		header("User-Agent", "RestAssured").   // dneonline.com drops Java's default "Java-http-client" agent
	accept(ContentType.XML).
	body(requestBody ).
	when().
	post("/calculator.asmx").
	then().
	statusCode(200).log().all().
	body(hasXPath("//*[local-name()='AddResult']", equalTo("5")));
	}
	

}
