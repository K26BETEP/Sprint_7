package ru.yandex.praktikum;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import io.restassured.RestAssured;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;

import static org.hamcrest.CoreMatchers.is;

@RunWith(Parameterized.class)
public class CourierCreateMissingFieldsTest {

    private final Courier courier;
    private final int expectedStatusCode;

    private CourierClient courierClient;
    private boolean courierCreated;

    private static long counter = System.nanoTime();

    public CourierCreateMissingFieldsTest(Courier courier, int expectedStatusCode) {
        this.courier = courier;
        this.expectedStatusCode = expectedStatusCode;
    }

    @Parameterized.Parameters(name = "Создание курьера без обязательного поля: {0}")
    public static Object[][] getMissingFieldCases() {
        return new Object[][]{
                {new Courier(null, "password123", "Саша"), 400},
                {new Courier("login" + System.nanoTime(), null, "Саша"), 400}
        };
    }

    @Before
    public void setUp() {
        RestAssured.baseURI = Config.BASE_URI;
        courierClient = new CourierClient();
    }


    @Test
    @DisplayName("Создание курьера без обязательного поля возвращает ошибку")
    @Description("Проверяет, что при создании курьера без login или без password возвращается код 400 " +
            "и сообщение \"Недостаточно данных для создания учетной записи\". " +
            "Успешно созданный courier (если тест попал в позитивный сценарий) удаляется в @After.")
    public void createCourierWithoutRequiredFieldReturnsError() {
        ValidatableResponse createResponse = courierClient.create(courier);

        int statusCode = createResponse.extract().statusCode();
        courierCreated = (statusCode == 201);

        createResponse.assertThat()
                .statusCode(expectedStatusCode)
                .and()
                .body("message", is("Недостаточно данных для создания учетной записи"));
    }

    @After
    public void tearDown() {
        if (courierCreated) {
            ValidatableResponse loginResponse = courierClient.login(
                    new CourierCredentials(courier.getLogin(), courier.getPassword()));
            int courierId = loginResponse.extract().path("id");
            if (courierId != 0) {
                courierClient.delete(courierId);
            }
        }
    }
}