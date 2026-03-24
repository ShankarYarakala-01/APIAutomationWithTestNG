package com.apiautomation.tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import java.io.FileReader;
import java.util.ArrayList;
import java.util.List;
import static io.restassured.RestAssured.*;
import static io.restassured.module.jsv.JsonSchemaValidator.*;

public class BookTest {
    Response response;
    String baseUrl;
    String validIsbn;

    @BeforeClass
    public void setup() throws Exception {
        JSONParser parser = new JSONParser();
        JSONObject config = (JSONObject) parser.parse(
                new FileReader("src/test/resources/config.json"));
        baseUrl = (String) config.get("baseUrl");
        JSONObject testData = (JSONObject) parser.parse(
                new FileReader("src/test/resources/TestData.json"));
        validIsbn = (String) testData.get("validIsbn");

        RestAssured.baseURI = baseUrl;
        response =
                given()
                        .queryParam("ISBN", validIsbn)
                        .when()
                        .get("/BookStore/v1/Book");
        System.out.println(response.asPrettyString());
    }
    @Test
    public void validateStatusCode() {
        Assert.assertEquals(response.getStatusCode(), 200);
    }
    @Test
    public void validateStatusLine() {
        Assert.assertTrue(response.getStatusLine().contains("OK"));
    }
    @Test
    public void validateSchema() {
        response.then()
                .assertThat()
                .body(matchesJsonSchemaInClasspath("./bookSchema.json"));
    }
    @Test
    public void validateFields() {
        List<String> fields = new ArrayList<>();
        fields.add("isbn");
        fields.add("title");
        fields.add("subTitle");
        fields.add("author");
        fields.add("publish_date");
        fields.add("publisher");
        fields.add("pages");
        fields.add("description");
        fields.add("website");
        for (String field : fields) {
            Assert.assertNotNull(response.jsonPath().get(field), field + " is missing");
        }
    }
    @Test
    public void validateISBN() {
        Assert.assertEquals(response.jsonPath().getString("isbn"), validIsbn);
    }
}