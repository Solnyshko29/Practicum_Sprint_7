package ru.practicum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.instanceOf;
import static ru.practicum.ScooterApi.getOrders;

@DisplayName("Получение списка заказов")
class GetOrdersTest {
    private static final int HTTP_OK = 200;
    private static final int PAGE_SIZE = 1;

    @Test
    @DisplayName("В теле ответа возвращается список заказов")
    void returnsOrdersList() {
        Response response = getOrders(PAGE_SIZE);

        assertOrdersListReturned(response);
    }

    @Step("Проверить статус и наличие массива orders в ответе")
    private void assertOrdersListReturned(Response response) {
        response.then()
                .statusCode(HTTP_OK)
                .body("orders", instanceOf(List.class));
    }
}
