package tests;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.junit.Test;
import steps.OrderSteps;

import static java.net.HttpURLConnection.HTTP_OK;
import static org.hamcrest.CoreMatchers.*;

public class GetOrdersListTest extends BaseTest {

    @Test
    @Step("Получение списка заказов")
    public void getOrdersListTest() {
        Response response = OrderSteps.getOrdersList();

        response.then()
                .statusCode(HTTP_OK)
                .body("orders", notNullValue())
                .body("pageInfo", notNullValue())
                .body("pageInfo.page", notNullValue())
                .body("pageInfo.total", notNullValue())
                .body("pageInfo.limit", notNullValue());
    }
}