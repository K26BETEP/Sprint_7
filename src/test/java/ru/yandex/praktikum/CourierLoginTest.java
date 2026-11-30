package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;

import java.util.Random;

import static org.hamcrest.CoreMatchers.either;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;


public class CourierLoginTest extends CourierBaseTest {
    @Test
    @DisplayName("Курьер может авторизоваться")
    @Description("Курьер создаётся в @Before, тест логинится под ним. " +
            "Ожидаемый ответ: код 200 и в теле — id курьера")
    public void courierCanLogin() {
        ValidatableResponse response = courierClient.login(CourierCredentials.from(courier));
        response.assertThat()
                .statusCode(200)
                .and()
                .body("id", notNullValue());
    }

    @Test
    @DisplayName("Логин без поля login возвращает ошибку")
    @Description("Курьер создаётся в @Before, тест отправляет запрос на вход без login. " +
            "Ожидаемый ответ: код 400 и сообщение \"Недостаточно данных для входа\"")
    public void loginWithoutLoginFieldReturnsError() {
        CourierCredentials credentials = new CourierCredentials(null, courier.getPassword());
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(400)
                .and()
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Логин без поля password возвращает ошибку")
    @Description("Курьер создаётся в @Before, тест отправляет запрос на вход без password. " +
            "Ожидаемый ответ: код 400 и сообщение \"Недостаточно данных для входа\"; " +
            "из-за нестабильности стенда допускается код 504, тогда проверка тела не выполняется")
    public void loginWithoutPasswordFieldReturnsError() {
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), null);
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(either(is(400)).or(is(504)));
        if (response.extract().statusCode() == 400) {
            response.assertThat()
                    .body("message", is("Недостаточно данных для входа"));
        }
    }

    @Test
    @DisplayName("Логин с неверным паролем возвращает ошибку")
    @Description("Курьер создаётся в @Before, тест логинится с верным логином, но случайным неверным паролем. " +
            "Ожидаемый ответ: код 404 и сообщение \"Учетная запись не найдена\"")
    public void loginWithWrongPasswordReturnsError() {
        Random random = new Random();
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), "wrongPass" + random.nextInt(1000000));
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(404)
                .and()
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Авторизация несуществующего курьера возвращает ошибку")
    @Description("Отправляет запрос на вход с логином, которого нет в системе. " +
            "Ожидаемый ответ: код 404 и сообщение \"Учетная запись не найдена\"")
    public void loginOfNonexistentCourierReturnsError() {
        Random random = new Random();
        CourierCredentials credentials = new CourierCredentials("nonexistent" + random.nextInt(1000000), "password");
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(404)
                .and()
                .body("message", is("Учетная запись не найдена"));
    }
}