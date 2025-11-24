package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierSystem;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import steps.CourierSteps;
import utils.TestDataGenerator;

import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

public class LoginCourierTest extends BaseTest {

    private CourierModel testCourier;
    private Integer courierId;

    @Before
    @Step("Создание тестового курьера")
    public void setUp() {
        testCourier = TestDataGenerator.getRandomCourier();
        CourierSteps.createCourier(testCourier)
                .then()
                .statusCode(HTTP_CREATED);
    }

    @Test
    @DisplayName("Успешный логин курьера")
    @Description("Проверяем, что курьер может войти в систему с валидными данными")
    @Step("Тест успешного логина курьера")
    public void loginCourierSuccessTest() {
        LoginCourierSystem loginData = new LoginCourierSystem(
                testCourier.getLogin(),
                testCourier.getPassword()
        );

        Response response = CourierSteps.loginCourier(loginData);

        response.then()
                .statusCode(HTTP_OK)
                .body("id", notNullValue());

        courierId = response.jsonPath().getInt("id");
        assertThat(courierId, not(0));
    }

    @Test
    @DisplayName("Логин курьера без логина")
    @Description("Проверяем, что курьер не может войти в систему с пустым полем логина")
    @Step("Тест логина курьера без логина")
    public void loginCourierWithoutLoginTest() {
        LoginCourierSystem loginData = new LoginCourierSystem();
        loginData.setPassword(testCourier.getPassword());

        Response response = CourierSteps.loginCourier(loginData);

       response.then()
               .statusCode(HTTP_BAD_REQUEST)
               .body("message", equalTo("Недостаточно данныхдля входа"));
    }

    @Test
    @DisplayName("Логин курьера без пароля")
    @Description("Проверяем, что курьер не может войти в систему с пустым полем пароля")
    @Step("Тест логина курьера без пароля")
    public void loginCourierWithoutPasswordTest() {
        LoginCourierSystem loginData = new LoginCourierSystem();
        loginData.setLogin(testCourier.getLogin());

        Response response = CourierSteps.loginCourier(loginData);

      response.then()
              .statusCode(HTTP_BAD_REQUEST)
              .body("message", equalTo("Недостаточно данных для входа"));
    }

    @Test
    @DisplayName("Логин курьера с неправильным паролем")
    @Description("Проверяем, что курьер не может войти в систему с неправильным паролем")
    @Step("Тест логина курьера с неправильным паролем")
    public void loginCourierWithWrongPasswordTest() {
        LoginCourierSystem loginData = new LoginCourierSystem(
                testCourier.getLogin(),
                "wrongpassword"
        );

        Response response = CourierSteps.loginCourier(loginData);

        response.then()
                .statusCode(HTTP_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @Test
    @DisplayName("Логин несуществующего курьера")
    @Description("Проверяем, что нельзя войти в систему под несуществующим пользователем")
    @Step("Тест логина несуществующего курьера")
    public void loginNonExistentCourierTest() {
        LoginCourierSystem loginData = new LoginCourierSystem(
                "nonexistentuser",
                "password123"
        );

        Response response = CourierSteps.loginCourier(loginData);

        response.then()
                .statusCode(HTTP_NOT_FOUND)
                .body("message", equalTo("Учетная запись не найдена"));
    }

    @After
    @Step("Удаление тестового курьера")
    public void tearDown() {
        if (courierId == null) {
            getCourierIdForCleanup();
        }

        if (courierId != null) {
            CourierSteps.deleteCourier(courierId)
                    .then()
                    .statusCode(HTTP_OK);
        }
    }
    @Step
    private void getCourierIdForCleanup(){
        if (testCourier != null) {
            LoginCourierSystem loginData = new LoginCourierSystem(
                    testCourier.getLogin(),
                    testCourier.getPassword()
            );
            Response loginResponse = CourierSteps.loginCourier(loginData);

            if (loginResponse.statusCode() == HTTP_OK){
                courierId = loginResponse.jsonPath().getInt("id");
            }
        }
    }
}