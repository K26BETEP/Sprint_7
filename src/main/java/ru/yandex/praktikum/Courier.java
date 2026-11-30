package ru.yandex.praktikum;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.Random;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Courier {
    private String login;
    private String password;
    private String firstName;

    public static Courier getRandom() {
        Random random = new Random();
        String login = "courier" + random.nextInt(1000000);
        String password = "pass" + random.nextInt(1000000);
        String firstName = "Саша";
        return new Courier(login, password, firstName);
    }
}