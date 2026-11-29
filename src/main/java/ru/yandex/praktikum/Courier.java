package ru.yandex.praktikum;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Random;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class Courier {
    private String login;
    private String password;
    private String firstName;

    public Courier(String login, String password, String firstName) {
        this.login = login;
        this.password = password;
        this.firstName = firstName;
    }

    public static Courier getRandom() {
        Random random = new Random();
        String login = "courier" + random.nextInt(1000000);
        String password = "pass" + random.nextInt(1000000);
        String firstName = "Саша";
        return new Courier(login, password, firstName);
    }

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public String getFirstName() {
        return firstName;
    }
}
