package ru.practicum;

import io.qameta.allure.Step;

import java.util.UUID;

final class Courier {
    private static final String LOGIN_PREFIX = "sprint7_";
    private static final String TEST_FIRST_NAME = "Sprint 7";

    private final String login;
    private final String password;
    private final String firstName;

    private Courier(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }

    static Courier unique() {
        return new Courier(uniqueLogin(), UUID.randomUUID().toString(), TEST_FIRST_NAME);
    }

    private static String uniqueLogin() {
        return LOGIN_PREFIX + UUID.randomUUID();
    }

    Courier withoutFirstName() {
        return new Courier(login, password, null);
    }

    @Step("Убрать из запроса поле {field}")
    Courier withoutCredential(CredentialField field) {
        return field == CredentialField.LOGIN
                ? new Courier(null, password, firstName)
                : new Courier(login, null, firstName);
    }

    @Step("Подставить новое значение поля {field}")
    Courier withDifferentCredential(CredentialField field) {
        return field == CredentialField.LOGIN
                ? new Courier(uniqueLogin(), password, firstName)
                : new Courier(login, UUID.randomUUID().toString(), firstName);
    }

    enum CredentialField {
        LOGIN,
        PASSWORD
    }
}
