package ru.practicum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.practicum.Courier.CredentialField;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.startsWith;
import static ru.practicum.Courier.CredentialField.PASSWORD;
import static ru.practicum.ScooterApi.assertCourierCreated;
import static ru.practicum.ScooterApi.assertError;
import static ru.practicum.ScooterApi.createCourier;
import static ru.practicum.ScooterApi.deleteCourierIfExists;

@DisplayName("Создание курьера")
class CreateCourierTest {
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_CONFLICT = 409;

    private static final String DUPLICATE_LOGIN_MESSAGE = "Этот логин уже используется";
    private static final String MISSING_DATA_MESSAGE = "Недостаточно данных для создания учетной записи";

    private Courier courier;

    @BeforeEach
    @Step("Подготовить данные курьера с уникальным логином")
    void prepareCourierData() {
        courier = Courier.unique();
    }

    @AfterEach
    void cleanUpCourier() {
        deleteCourierIfExists(courier);
    }

    @Test
    @DisplayName("Курьер создаётся с обязательными полями")
    void createsCourierWithRequiredFields() {
        Response response = createCourier(courier.withoutFirstName());

        assertCourierCreated(response);
    }

    @Test
    @DisplayName("Повторный запрос с теми же данными отклоняется")
    void rejectsIdenticalCourier() {
        assertCourierCreated(createCourier(courier));

        Response duplicateResponse = createCourier(courier);

        assertError(duplicateResponse, HTTP_CONFLICT, startsWith(DUPLICATE_LOGIN_MESSAGE));
    }

    @Test
    @DisplayName("Курьер с занятым логином и другим паролем не создаётся")
    void rejectsUsedLoginWithDifferentPassword() {
        assertCourierCreated(createCourier(courier));
        Courier courierWithSameLogin = courier.withDifferentCredential(PASSWORD);

        Response response = createCourier(courierWithSameLogin);

        assertError(response, HTTP_CONFLICT, startsWith(DUPLICATE_LOGIN_MESSAGE));
    }

    @ParameterizedTest(name = "Запрос без поля {0} отклоняется")
    @EnumSource(CredentialField.class)
    void rejectsCourierWithoutRequiredField(CredentialField missingField) {
        Courier requestBody = courier.withoutCredential(missingField);

        Response response = createCourier(requestBody);

        assertError(response, HTTP_BAD_REQUEST, is(MISSING_DATA_MESSAGE));
    }
}
