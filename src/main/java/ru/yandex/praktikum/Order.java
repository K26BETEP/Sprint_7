package ru.yandex.praktikum;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Random;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Order {
    private List<String> color;
    private String firstName;
    private String lastName;
    private String address;
    private String metroStation;
    private String phone;
    private int rentTime;
    private String deliveryDate;
    private String comment;

    public static Order getRandomOrder(List<String> color) {
        Random random = new Random();
        Order order = new Order();
        order.color = color;
        order.firstName = "Аня" + random.nextInt(1000000);
        order.lastName = "Петрова";
        order.address = "ул. Ленина, 1";
        order.metroStation = "4";
        order.phone = "+7 999 " + random.nextInt(1000000);
        order.rentTime = 5;
        order.deliveryDate = "2026-12-01";
        order.comment = "Оставьте у двери";
        return order;
    }

    public List<String> getColor() {
        return color;
    }
}
