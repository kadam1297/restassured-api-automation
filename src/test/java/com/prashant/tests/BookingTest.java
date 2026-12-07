package com.prashant.tests;

import io.restassured.RestAssured;
//import jdk.jfr.ContentType;
import io.restassured.http.ContentType;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import static org.hamcrest.Matchers.*;

import static io.restassured.RestAssured.given;

public class BookingTest {
    String token;
    int bookingId;

    @BeforeClass
    public void setUp(){
        RestAssured.baseURI = "https://restful-booker.herokuapp.com";
        token = given().contentType(ContentType.JSON).body("{\"username\":\"admin\",\"password\":\"password123\"}").when().post("/auth").then().statusCode(200).extract().path("token");

    }

    @Test(priority = 1)
    public void createBookingTest(){
        String body = "{\"firstname\":\"Prashant\",\"lastname\":\"Kadam\",\"totalprice\":5000,\"depositpaid\":true,\"bookingdates\":{\"checkin\":\"2026-12-10\",\"checkout\":\"2026-12-15\"},\"additionalneeds\":\"Breakfast\"}";
        bookingId = given().contentType(io.restassured.http.ContentType.JSON).body(body).when().post("/booking").then().statusCode(200).body("booking.firstname",equalTo("Prashant")).extract().path("bookingid");

    }

    @Test(priority = 2)
    public void getBooking(){
        given().pathParam("id", bookingId).when().get("/booking/{id}").then().statusCode(200).body("lastname", equalTo("Kadam")).time(lessThan(5000L));


    }

    @Test(priority = 3)
    public void updateBooking(){
        given().contentType(ContentType.JSON).header("Cookie","token=" + token).pathParam("id",bookingId).when().delete("/booking/{id}").then().statusCode(201);

    }
    @Test(priority = 4)
    public void deleteBooking(){
        String body = "{\"firstname\":\"Temp\",\"lastname\":\"User\",\"totalprice\":100,\"depositpaid\":true,\"bookingdates\":{\"checkin\":\"2026-12-10\",\"checkout\":\"2026-12-11\"},\"additionalneeds\":\"None\"}";

        int idToDelete = given().contentType(ContentType.JSON).body(body)
                .when().post("/booking")
                .then().statusCode(200)
                .extract().path("bookingid");

        given().log().all()
                .header("Cookie", "token=" + token)
                .pathParam("id", idToDelete)
                .when()
                .delete("/booking/{id}")
                .then()
                .log().all()
                .statusCode(201);
    }


}
