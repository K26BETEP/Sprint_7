package ru.yandex.praktikum;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.response.ValidatableResponse;
import io.restassured.RestAssured;


import static io.restassured.RestAssured.given;

public class CourierClient {
    private static final String CREATE_PATH = "/api/v1/courier";
    private static final String LOGIN_PATH = "/api/v1/courier/login";
    private static final String DELETE_PATH = "/api/v1/courier/";

    static {
        RestAssured.baseURI = "https://qa-scooter.praktikum-services.ru";
    }


    @Step("Создание курьера")
    public ValidatableResponse create(Courier courier) {
        return postWithRetry(CREATE_PATH, courier);
    }

    @Step("Логин курьера")
    public ValidatableResponse login(CourierCredentials credentials) {
        return postWithRetry(LOGIN_PATH, credentials);
    }

    @Step("Удаление курьера")
    public ValidatableResponse delete(int courierId) {
        return given()
                .header("Content-type", "application/json")
                .when()
                .delete(DELETE_PATH + courierId)
                .then();
    }

    private ValidatableResponse postWithRetry(String path, Object body) {
        for (int attempt = 0; ; attempt++) {
            try {
                Response response = given()
                        .header("Content-type", "application/json")
                        .and()
                        .body(body)
                        .when()
                        .post(path);
                if (response.statusCode() == 504 && attempt < 1) {
                    sleepQuietly();
                    continue;
                }
                return response.then();
            } catch (RuntimeException e) {
                if (attempt < 1 && isConnectionRefused(e)) {
                    sleepQuietly();
                    continue;
                }
                throw e;
            }
        }
    }

    private boolean isConnectionRefused(Throwable error) {
        Throwable cause = error;
        while (cause != null) {
            if (cause instanceof java.net.ConnectException) {
                return true;
            }
            cause = cause.getCause();
        }
        return false;
    }

    private void sleepQuietly() {
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
