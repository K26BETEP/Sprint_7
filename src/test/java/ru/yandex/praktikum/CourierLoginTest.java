package ru.yandex.praktikum;

import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Test;

import java.util.Random;

import static org.hamcrest.CoreMatchers.either;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;


public class CourierLoginTest extends BaseTest {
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

    private void createCourierForLoginTests() {
        courier = Courier.getRandom();
        ValidatableResponse create = courierClient.create(courier);
        if (create.extract().statusCode() != 201) {
            courier = null;
        }
    }

    @Test
    public void courierCanLogin() {
        createCourierForLoginTests();
        ValidatableResponse response = courierClient.login(CourierCredentials.from(courier));
        response.assertThat()
                .statusCode(200)
                .and()
                .body("id", notNullValue());
    }

    @Test
    public void loginWithoutLoginFieldReturnsError() {
        createCourierForLoginTests();
        CourierCredentials credentials = new CourierCredentials(null, courier.getPassword());
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(400)
                .and()
                .body("message", is("Недостаточно данных для входа"));
    }

    @Test
    public void loginWithoutPasswordFieldReturnsError() {
        createCourierForLoginTests();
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
    public void loginWithWrongPasswordReturnsError() {
        createCourierForLoginTests();
        Random random = new Random();
        CourierCredentials credentials = new CourierCredentials(courier.getLogin(), "wrongPass" + random.nextInt(1000000));
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(404)
                .and()
                .body("message", is("Учетная запись не найдена"));
    }

    @Test
    public void loginOfNonexistentCourierReturnsError() {
        createCourierForLoginTests();
        Random random = new Random();
        CourierCredentials credentials = new CourierCredentials("nonexistent" + random.nextInt(1000000), "password");
        ValidatableResponse response = courierClient.login(credentials);
        response.assertThat()
                .statusCode(404)
                .and()
                .body("message", is("Учетная запись не найдена"));
    }
}
