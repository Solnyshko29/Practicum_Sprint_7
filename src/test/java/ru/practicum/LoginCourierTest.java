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

import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.is;
import static ru.practicum.ScooterApi.assertCourierCreated;
import static ru.practicum.ScooterApi.assertError;
import static ru.practicum.ScooterApi.createCourier;
import static ru.practicum.ScooterApi.deleteCourierIfExists;
import static ru.practicum.ScooterApi.logInCourier;

@DisplayName("Авторизация курьера")
class LoginCourierTest {
    private static final int HTTP_OK = 200;
    private static final int HTTP_BAD_REQUEST = 400;
    private static final int HTTP_NOT_FOUND = 404;

    private static final String MISSING_CREDENTIALS_MESSAGE = "Недостаточно данных для входа";
    private static final String ACCOUNT_NOT_FOUND_MESSAGE = "Учетная запись не найдена";

    private Courier courier;

    @BeforeEach
    @Step("Подготовить уникальные учётные данные")
    void prepareCourierData() {
        courier = Courier.unique();
    }

    @AfterEach
    void cleanUpCourier() {
        deleteCourierIfExists(courier);
    }

    @Test
    @DisplayName("Курьер авторизуется и получает id")
    void logsInExistingCourier() {
        registerCourier();

        Response response = logInCourier(courier);

        assertLoggedIn(response);
    }

    @ParameterizedTest(name = "Авторизация без поля {0} отклоняется")
    @EnumSource(CredentialField.class)
    void rejectsMissingCredential(CredentialField field) {
        registerCourier();
        Courier credentials = courier.withoutCredential(field);

        Response response = logInCourier(credentials);

        assertError(response, HTTP_BAD_REQUEST, is(MISSING_CREDENTIALS_MESSAGE));
    }

    @ParameterizedTest(name = "Авторизация с неверным полем {0} отклоняется")
    @EnumSource(CredentialField.class)
    void rejectsWrongCredential(CredentialField field) {
        registerCourier();
        Courier credentials = courier.withDifferentCredential(field);

        Response response = logInCourier(credentials);

        assertError(response, HTTP_NOT_FOUND, is(ACCOUNT_NOT_FOUND_MESSAGE));
    }

    @Test
    @DisplayName("Несуществующий курьер не может авторизоваться")
    void rejectsUnknownCourier() {
        Response response = logInCourier(courier);

        assertError(response, HTTP_NOT_FOUND, is(ACCOUNT_NOT_FOUND_MESSAGE));
    }

    @Step("Зарегистрировать курьера для теста")
    private void registerCourier() {
        assertCourierCreated(createCourier(courier));
    }

    @Step("Проверить успешную авторизацию и id курьера")
    private void assertLoggedIn(Response response) {
        response.then()
                .statusCode(HTTP_OK)
                .body("id", greaterThan(0));
    }
}
