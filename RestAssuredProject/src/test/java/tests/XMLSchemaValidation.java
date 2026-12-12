package tests;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasXPath;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.StringReader;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;

import org.apache.commons.io.IOUtils;
import org.testng.Assert;
import org.testng.annotations.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;

public class XMLSchemaValidation {

	@Test
	public void schemavalidation() throws Exception
	{
		
		
File file =new File("./SoapRequest/Add.xml"); 
		
		if(file.exists())
			System.out.println(" >>File Exists");
		
		FileInputStream fileInputStream =new FileInputStream(file);
		String requestBody =IOUtils.toString(fileInputStream,"UTF-8");
		// The old Syracuse calculator (ecs.syr.edu/Calc.asmx) is gone; DNE Online offers the same Add operation (http only)
		RestAssured.baseURI="http://www.dneonline.com";

		String responseXml =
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
	body(hasXPath("//*[local-name()='AddResult']", equalTo("5"))).
	extract().asString();

		// calculator.xsd describes <AddResponse>, which the service wraps in a SOAP <Envelope>,
		// so pull <AddResponse> out of the SOAP body and validate just that element against the XSD.
		DocumentBuilderFactory dbf = DocumentBuilderFactory.newInstance();
		dbf.setNamespaceAware(true);
		Document doc = dbf.newDocumentBuilder().parse(new InputSource(new StringReader(responseXml)));
		Element addResponse = (Element) doc.getElementsByTagNameNS("http://tempuri.org/", "AddResponse").item(0);
		Assert.assertNotNull(addResponse, "AddResponse element missing from SOAP body");

		Schema schema = SchemaFactory.newInstance(XMLConstants.W3C_XML_SCHEMA_NS_URI)
				.newSchema(getClass().getClassLoader().getResource("calculator.xsd"));
		schema.newValidator().validate(new DOMSource(addResponse));   // throws SAXException if it doesn't match
		System.out.println(" >>AddResponse matches calculator.xsd");
	}
		
		
	}
	
	
	
	
	
	

