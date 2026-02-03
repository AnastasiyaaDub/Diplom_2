package general;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class OrderGeneral {

    @Step("Получение списка ингредиентов")
    public static Response getIngredients() {
        return given()
                .when()
                .get(Config.INGREDIENTS);
    }

    @Step("Создание заказа")
    public static Response createOrder(String accessToken, List<String> ingredientIds) {
        Map<String, Object> orderData = Map.of("ingredients", ingredientIds);

        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderData)
                .when()
                .post(Config.CREATING_AN_ORDER);
    }

    @Step("Получение заказов пользователя")
    public static Response getUserOrders(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(Config.USER_ORDERS);
    }
}
