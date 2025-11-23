package tests;

import io.qameta.allure.Description;
import io.qameta.allure.Step;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import model.OrderModel;
import org.junit.After;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.Parameterized;
import steps.OrderSteps;
import utils.TestDataGenerator;

import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.Collection;

@RunWith(Parameterized.class)
public class CreateOrderTest extends BaseTest {

    private final String[] colors;
    private Integer trackId;

    public CreateOrderTest(String[] colors) {
        this.colors = colors;
    }

    @Parameterized.Parameters(name = "Цвета: {0}")
    @Step("Получение тестовых данных для параметризованного теста")
    public static Collection<Object[]> getColorData() {
        return Arrays.asList(new Object[][]{
                {new String[]{"BLACK"}},
                {new String[]{"GREY"}},
                {new String[]{"BLACK", "GREY"}},
                {new String[]{}}
        });
    }

    @Test
    @DisplayName("Создание заказа с разными цветами")
    @Description("Проверяем создание заказа с различными комбинациями цветов: BLACK, GREY, оба цвета, без цвета")
    @Step("Тест создания заказа с цветами: {colors}")
    public void createOrderWithDifferentColorsTest() {
        OrderModel order = TestDataGenerator.getRandomOrder(colors);

        Response response = OrderSteps.createOrder(order);

        response.then()
                .statusCode(HTTP_CREATED)
                .body("track", notNullValue());

        trackId = response.jsonPath().getInt("track");
        assertThat(trackId, notNullValue());
    }

    @After
    @Step("Отмена тестового заказа с trackId: {trackId}")
    public void tearDown() {
        if (trackId != null) {
            try {
                // Пытаемся отменить заказ, но не падаем если не получается
                Response cancelResponse = OrderSteps.cancelOrder(trackId);
                if (cancelResponse.statusCode() != HTTP_OK) {
                    System.out.println("Не удалось отменить заказ с trackId: " + trackId +
                            ". Код ответа: " + cancelResponse.statusCode() +
                            ". Ответ: " + cancelResponse.asString());
                }
            } catch (Exception e) {
                System.out.println("Исключение при отмене заказа: " + e.getMessage());
            }
        }
    }
}