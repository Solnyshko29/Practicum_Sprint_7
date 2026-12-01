package ru.practicum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import ru.practicum.Order.Color;

import java.util.List;
import java.util.stream.Stream;

import static org.hamcrest.Matchers.instanceOf;
import static ru.practicum.Order.Color.BLACK;
import static ru.practicum.Order.Color.GREY;
import static ru.practicum.ScooterApi.cancelOrder;
import static ru.practicum.ScooterApi.createOrder;

@DisplayName("Создание заказа")
class CreateOrderTest {
    private static final int HTTP_CREATED = 201;

    private Integer orderTrack;

    @ParameterizedTest(name = "Заказ создаётся {0}")
    @MethodSource("orderColors")
    void createsOrder(String scenario, List<Color> colors) {
        Order order = Order.testOrder(colors);

        Response response = createOrder(order);

        orderTrack = assertOrderCreated(response);
    }

    static Stream<Arguments> orderColors() {
        return Stream.of(
                Arguments.of("с цветом BLACK", List.of(BLACK)),
                Arguments.of("с цветом GREY", List.of(GREY)),
                Arguments.of("с обоими цветами", List.of(BLACK, GREY)),
                Arguments.of("без поля color", null)
        );
    }

    @AfterEach
    void cancelCreatedOrder() {
        if (orderTrack != null) {
            cancelOrder(orderTrack);
        }
    }

    @Step("Проверить создание заказа и получить трек из ответа")
    private int assertOrderCreated(Response response) {
        return response.then()
                .statusCode(HTTP_CREATED)
                .body("track", instanceOf(Integer.class))
                .extract()
                .path("track");
    }
}
