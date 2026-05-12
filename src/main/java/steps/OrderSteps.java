package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import model.OrderModel;

import java.util.HashMap;
import java.util.Map;

import static constants.Endpoints.*;
import static io.restassured.RestAssured.given;

public class OrderSteps {

    @Step("Создание заказа")
    public static Response createOrder(OrderModel orderModel) {
        return given()
                .header("Content-type", "application/json")
                .body(orderModel)
                .when()
                .post(CREATE_ORDER);
    }

    @Step("Получение списка заказов")
    public static Response getOrdersList() {
        return given()
                .when()
                .get(GET_ORDERS_LIST);
    }

    @Step("Отмена заказа")
    public static Response cancelOrder(int trackId) {
        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("track", trackId);

        return given()
                .header("Content-type", "application/json")
                .body(requestBody)
                .when()
                .put(CANCEL_ORDER);
    }
}