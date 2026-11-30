package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

import static org.hamcrest.Matchers.notNullValue;

@RunWith(Parameterized.class)
public class OrderCreateTest extends BaseTest {

    private final java.util.List<String> color;
    private final String description;

    public OrderCreateTest(java.util.List<String> color, String description) {
        this.color = color;
        this.description = description;
    }

    @Parameterized.Parameters(name = "Цвет самоката: {1}")
    public static Collection<Object[]> getData() {
        return Arrays.asList(new Object[][]{
                {Arrays.asList("BLACK"), "BLACK"},
                {Arrays.asList("GREY"), "GREY"},
                {Arrays.asList("BLACK", "GREY"), "BLACK и GREY"},
                {new ArrayList<String>(), "без цвета"}
        });
    }

    @Test
    @DisplayName("Заказ можно создать")
    @Description("Создаёт заказ с корректными данными; цвет самоката задаётся параметрами теста " +
            "(один цвет, оба цвета или без поля color вовсе). " +
            "Ожидаемый ответ: код 201 и в теле приходит track заказа")
    public void orderCanBeCreated() {
        Order order = Order.getRandomOrder(color);
        ValidatableResponse response = orderClient.create(order);
        response.assertThat()
                .statusCode(201)
                .and()
                .body("track", notNullValue());
    }
}