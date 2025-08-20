package com.api.test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;

import static org.hamcrest.Matchers.containsString;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import io.restassured.RestAssured;
import static io.restassured.RestAssured.given;
import io.restassured.response.Response;

public class LamdaBDD_RestAssured_test {

    private void writeResponseToFile(String fileName, String content) {
        try {
            File file = new File("target/api-responses/" + fileName);
            file.getParentFile().mkdirs();
            try (FileWriter writer = new FileWriter(file)) {
                writer.write(content);
            }
            System.out.println("Response written to: " + file.getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    public void testHomePageStatusAndContent() {
        RestAssured.baseURI = "https://ecommerce-playground.lambdatest.io";

        Response response = given()
                .when()
                .get("/");

        // Assertions
        response.then()
                .statusCode(200)
                .header("Content-Type", containsString("text/html"))
                .body(containsString("Your Store"));

        // Save response body
        writeResponseToFile("homepage.html", response.getBody().asString());
    }

    @Test
    public void testSearchPhonesPage() {
        RestAssured.baseURI = "https://ecommerce-playground.lambdatest.io";

        Response response = given()
                .queryParam("search", "phone")
                .when()
                .get("/index.php?route=product/search");

        // Assertions
        response.then()
                .statusCode(200)
                .body(containsString("Search - phone"))
                .body(containsString("Phone"));

        // Save response body
        writeResponseToFile("search-phone.html", response.getBody().asString());
    }

    @ParameterizedTest
    @ValueSource(strings = {"macbook", "phone", "camera"})
    public void testMultipleSearchTerms(String term) {
        RestAssured.baseURI = "https://ecommerce-playground.lambdatest.io";

        given()
                .queryParam("search", term)
                .when()
                .get("/index.php?route=product/search")
                .then()
                .statusCode(200)
                .body(containsString(term));
    }

}
