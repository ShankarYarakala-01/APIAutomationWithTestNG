package tests;

import base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.TestData;
import java.util.ArrayList;
import java.util.List;
import static io.restassured.RestAssured.*;
import static io.restassured.module.jsv.JsonSchemaValidator.*;

public class BookTest extends BaseTest {
    Response response;
    @BeforeClass
    public void getResponse() {
        response = given().queryParam("ISBN", TestData.VALID_ISBN).when().get("/BookStore/v1/Book");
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
                .body(matchesJsonSchemaInClasspath("bookSchema.json"));
    }
    @Test
    public void validateFieldsUsingList() {
        List<String> expectedFields = new ArrayList<>();
        expectedFields.add("isbn");
        expectedFields.add("title");
        expectedFields.add("subTitle");
        expectedFields.add("author");
        expectedFields.add("publish_date");
        expectedFields.add("publisher");
        expectedFields.add("pages");
        expectedFields.add("description");
        expectedFields.add("website");

        for (String field : expectedFields) {
            Assert.assertNotNull(response.jsonPath().get(field),
                    field + " is missing in response");
        }
    }
}