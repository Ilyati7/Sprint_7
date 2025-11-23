package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.CourierModel;
import model.LoginCourierSystem;
import static constants.Endpoints.*;
import static io.restassured.RestAssured.given;

public class CourierSteps {

    @Step("Создание курьера")
    public static Response createCourier(CourierModel courierModel) {
        return given()
                .header("Content-type", "application/json")
                .body(courierModel)
                .when()
                .post(CREATE_COURIER);
    }

    @Step("Логин курьера")
    public static Response loginCourier(LoginCourierSystem loginCourierSystem) {
        return given()
                .header("Content-type", "application/json")
                .body(loginCourierSystem)
                .when()
                .post(LOGIN_COURIER);
    }

    @Step("Удаление курьера")
    public static Response deleteCourier(int courierId) {
        return given()
                .when()
                .delete(DELETE_COURIER + courierId);
    }
}