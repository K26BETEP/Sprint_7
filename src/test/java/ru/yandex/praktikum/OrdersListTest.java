package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;

import java.util.List;

import static org.hamcrest.Matchers.isA;

public class OrdersListTest extends BaseTest {

    @Test
    @DisplayName("В теле ответа возвращается список заказов")
    @Description("Ожидаемый ответ: код 200 и в теле — объект orders со списком заказов")
    public void ordersListIsReturned() {
        ValidatableResponse response = orderClient.getOrders();
        response.assertThat()
                .statusCode(200)
                .and()
                .body("orders", isA(List.class));
    }
}
