package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;


import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.containsString;


public class CourierCreateTest extends BaseTest {
    private Courier courier;

    @After
    public void tearDown() {
        if (courier != null) {
            ValidatableResponse login = courierClient.login(CourierCredentials.from(courier));
            if (login.extract().statusCode() == 200) {
                int courierId = login.extract().path("id");
                courierClient.delete(courierId);
            }
        }
    }

    @Test
    @DisplayName("Курьера можно создать")
    @Description("Ожидаемый ответ: код 201 и ok: true")
    public void courierCanBeCreated() {
        courier = Courier.getRandom();
        ValidatableResponse response = courierClient.create(courier);
        response.assertThat()
                .statusCode(201)
                .and()
                .body("ok", is(true));
    }

    @Test
    @DisplayName("Нельзя создать двух одинаковых курьеров")
    @Description("Создаёт курьера с уникальными данными, затем повторяет запрос с тем же логином. " +
            "Ожидаемый ответ: код 409 и сообщение \"Этот логин уже используется\"")
    public void cannotCreateDuplicateCourier() {
        courier = Courier.getRandom();
        courierClient.create(courier);
        ValidatableResponse response = courierClient.create(courier);
        response.assertThat()
                .statusCode(409)
                .and()
                .body("message", containsString("Этот логин уже используется"));
    }
}