package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierSystem;
import org.junit.After;
import org.junit.Test;
import steps.CourierSteps;
import utils.TestDataGenerator;

import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.*;

public class CreateCourierTest extends BaseTest {

    private Integer courierId;
    private CourierModel testCourier;

    @Test
    @DisplayName("Успешное создание курьера")
    @Description("Проверяем, что курьер может быть создан с валидными данными")
    @Step("Тест успешного создания курьера")
    public void createCourierSuccessTest() {
        testCourier = TestDataGenerator.getRandomCourier();

        Response response = CourierSteps.createCourier(testCourier);

        response.then()
                .statusCode(HTTP_CREATED)
                .body("ok", equalTo(true));
    }

    @Test
    @DisplayName("Создание дубликата курьера")
    @Description("Проверяем, что нельзя создать двух одинаковых курьеров")
    @Step("Тест создания дубликата курьера")
    public void createDuplicateCourierTest() {
        testCourier = TestDataGenerator.getRandomCourier();

        // Создаем первого курьера
        CourierSteps.createCourier(testCourier);

        // Пытаемся создать такого же курьера
        Response response = CourierSteps.createCourier(testCourier);

        response.then()
                .statusCode(HTTP_CONFLICT)
                .body("message", equalTo("Этот логин уже используется")); // ИСПРАВЛЕНО
    }

    @Test
    @DisplayName("Создание курьера без логина")
    @Description("Проверяем, что нельзя создать курьера без логина")
    @Step("Тест создания курьера без логина")
    public void createCourierWithoutLoginTest() {
        CourierModel courierWithoutLogin = new CourierModel();
        courierWithoutLogin.setPassword("password123");
        courierWithoutLogin.setFirstName("John");

        Response response = CourierSteps.createCourier(courierWithoutLogin);

        response.then()
                .statusCode(HTTP_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @Test
    @DisplayName("Создание курьера без пароля")
    @Description("Проверяем, что нельзя создать курьера без пароля")
    @Step("Тест создания курьера без пароля")
    public void createCourierWithoutPasswordTest() {
        CourierModel courierWithoutPassword = new CourierModel();
        courierWithoutPassword.setLogin("testlogin");
        courierWithoutPassword.setFirstName("John");

        Response response = CourierSteps.createCourier(courierWithoutPassword);

        response.then()
                .statusCode(HTTP_BAD_REQUEST)
                .body("message", equalTo("Недостаточно данных для создания учетной записи"));
    }

    @After
    @Step("Удаление тестового курьера")
    public void tearDown() {
        if (testCourier != null && courierId == null) {
            // Получаем ID курьера для удаления
            LoginCourierSystem loginData = new LoginCourierSystem(
                    testCourier.getLogin(),
                    testCourier.getPassword()
            );
            Response loginResponse = CourierSteps.loginCourier(loginData);

            if (loginResponse.statusCode() == HTTP_OK) {
                courierId = loginResponse.jsonPath().getInt("id");
            }
        }

        if (courierId != null) {
            CourierSteps.deleteCourier(courierId)
                    .then()
                    .statusCode(HTTP_OK);
        }
    }
}