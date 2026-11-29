package ru.yandex.praktikum;

import io.restassured.RestAssured;
import org.junit.Before;

public class BaseTest {
    protected CourierClient courierClient;
    protected OrderClient orderClient;

    @Before
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        courierClient = new CourierClient();
        orderClient = new OrderClient();
    }
}
