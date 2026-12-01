package ru.practicum;

import io.qameta.allure.Step;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

final class Order {
    private final String firstName = "Тест";
    private final String lastName = "Самокат";
    private final String address = "Учебный адрес";
    private final String metroStation = "4";
    private final String phone = "+70000000000";
    private final int rentTime = 1;
    private final String deliveryDate = LocalDate.now().plusDays(1).toString();
    private final String comment = "Sprint 7 " + UUID.randomUUID();
    private final List<Color> color;

    private Order(List<Color> color) {
        this.color = color;
    }

    @Step("Подготовить данные тестового заказа")
    static Order testOrder(List<Color> color) {
        return new Order(color);
    }

    enum Color {
        BLACK,
        GREY
    }
}
