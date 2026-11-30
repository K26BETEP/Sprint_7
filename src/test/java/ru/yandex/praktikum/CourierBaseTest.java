package ru.yandex.praktikum;

import io.restassured.response.ValidatableResponse;
import org.junit.After;
import org.junit.Before;

public class CourierBaseTest extends BaseTest {
    protected Courier courier;
    protected int courierId;

    @Before
    public void prepareCourier() {
        courier = Courier.getRandom();
        courierClient.create(courier);
    }

    @After
    public void deleteCourier() {
        if (courier == null) {
            return;
        }
        ValidatableResponse login = courierClient.login(CourierCredentials.from(courier));
        if (login.extract().statusCode() == 200) {
            courierId = login.extract().path("id");
            if (courierId > 0) {
                courierClient.delete(courierId);
            }
        }
    }
}