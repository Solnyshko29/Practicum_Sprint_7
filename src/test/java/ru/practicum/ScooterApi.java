package ru.practicum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.hamcrest.Matcher;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;

final class ScooterApi {
    private static final String BASE_URI = "https://qa-scooter.education-services.ru";
    private static final String COURIER_PATH = "/api/v1/courier";
    private static final String ORDERS_PATH = "/api/v1/orders";

    private static final int HTTP_OK = 200;
    private static final int HTTP_CREATED = 201;
    private static final int HTTP_NOT_FOUND = 404;

    @Step("Отправить запрос на создание курьера")
    static Response createCourier(Courier courier) {
        return request()
                .body(courier)
                .post(COURIER_PATH);
    }

    @Step("Отправить запрос на авторизацию курьера")
    static Response logInCourier(Courier courier) {
        return request()
                .body(courier.withoutFirstName())
                .post(COURIER_PATH + "/login");
    }

    @Step("Удалить тестового курьера, если он существует")
    static void deleteCourierIfExists(Courier courier) {
        Response loginResponse = logInCourier(courier);
        if (loginResponse.statusCode() != HTTP_NOT_FOUND) {
            int courierId = loginResponse.then()
                    .statusCode(HTTP_OK)
                    .body("id", greaterThan(0))
                    .extract()
                    .path("id");
            deleteCourier(courierId);
        }
    }

    @Step("Удалить курьера с id {courierId}")
    private static void deleteCourier(int courierId) {
        request()
                .delete(COURIER_PATH + "/{id}", courierId)
                .then()
                .statusCode(HTTP_OK)
                .body("ok", is(true));
    }

    @Step("Отправить запрос на создание заказа")
    static Response createOrder(Order order) {
        return request()
                .body(order)
                .post(ORDERS_PATH);
    }

    @Step("Отменить тестовый заказ с треком {track}")
    static void cancelOrder(int track) {
        request()
                .queryParam("track", track)
                .put(ORDERS_PATH + "/cancel")
                .then()
                .statusCode(HTTP_OK)
                .body("ok", is(true));
    }

    @Step("Запросить список заказов с лимитом {limit}")
    static Response getOrders(int limit) {
        return request()
                .queryParam("limit", limit)
                .get(ORDERS_PATH);
    }

    @Step("Проверить, что курьер создан")
    static void assertCourierCreated(Response response) {
        response.then()
                .statusCode(HTTP_CREATED)
                .body("ok", is(true));
    }

    @Step("Проверить HTTP-статус {statusCode} и сообщение об ошибке")
    static void assertError(Response response, int statusCode, Matcher<String> message) {
        response.then()
                .statusCode(statusCode)
                .body("message", message);
    }

    private static RequestSpecification request() {
        return given()
                .baseUri(BASE_URI)
                .contentType(JSON);
    }
}
