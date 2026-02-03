import general.Config;

import general.OrderGeneral;
import general.User;
import general.UserGeneral;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import java.util.*;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.Assert.assertFalse;


public class OrderCreationTest {

    @BeforeClass
    public static void setupClass() {
        RestAssured.baseURI = Config.BASE_URL;
    }

    private String accessToken;


    @After
    public void tearDown() {
        if (accessToken != null) {
            UserGeneral.deleteUser(accessToken);
        }
    }

    private List<String> getRealIngredientIds() {
        Response response = OrderGeneral.getIngredients();
        response.then().statusCode(200);
        return response.jsonPath().getList("data._id");
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    public void createOrderWithAuthAndIngredientsSuccess() {

        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        accessToken = createResponse.path("accessToken");

        // Получаем ингредиенты
        List<String> ingredientIds = getRealIngredientIds();
        assertFalse("Должны быть доступные ингредиенты", ingredientIds.isEmpty());

        // Берём несколько ингредиентов
        List<String> orderIngredients = Arrays.asList(
                ingredientIds.get(0),
                ingredientIds.get(2),
                ingredientIds.get(7)
        );

        // Создаём заказ
        Response orderResponse = OrderGeneral.createOrder(accessToken, orderIngredients);

        orderResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("order.number", notNullValue())
                .body("order._id", notNullValue())
                .body("order.ingredients", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    public void createOrderWithoutAuthShouldFail() {

        List<String> ingredientIds = getRealIngredientIds();
        String bunId = ingredientIds.get(0);
        String fillingId = ingredientIds.get(2);

        // Формируем данные для заказа
        Map<String, Object> orderData = Map.of(
                "ingredients", Arrays.asList(bunId, fillingId, bunId)
        );

        //Пытаемся создать заказ БЕЗ авторизации
        Response orderResponse = given()
                .header("Content-type", "application/json")
                .body(orderData)
                .post(Config.CREATING_AN_ORDER);


        //Должна быть ошибка 401 (Unauthorized)
        orderResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", not(blankOrNullString()));

        System.out.println("Попытка создания заказа без авторизации отклонена");
    }

    @Test
    @DisplayName("Создание заказа с пустым массивом ингредиентов")
    public void createOrderWithEmptyIngredientsShouldFail() {

        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        accessToken = createResponse.path("accessToken");

        // Формируем заказ с пустым массивом ингредиентов
        Map<String, Object> orderData = Map.of(
                "ingredients", Collections.emptyList()
        );

        // Отправляем запрос
        Response orderResponse = given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderData)
                .post(Config.CREATING_AN_ORDER);

        // Должна быть ошибка 400 (Bad Request)
        orderResponse.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", not(blankOrNullString()));

        System.out.println("Заказ с пустым списком ингредиентов отклонен");
    }

    @Test
    @DisplayName("Создание заказа без поля ingredients")
    public void createOrderWithoutIngredientsFieldShouldFail() {

        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        accessToken = createResponse.path("accessToken");

        // Отправляем запрос вообще без поля ingredients
        Map<String, Object> emptyBody = Map.of(

        );

        Response orderResponse = given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(emptyBody)
                .post(Config.CREATING_AN_ORDER);

        // Должна быть ошибка
        orderResponse.then()
                .statusCode(400)
                .body("success", equalTo(false));

        System.out.println("Заказ без поля ingredients отклонен");
    }

    @Test
    @DisplayName("Создание заказа с null значением ingredients")
    public void createOrderWithNullIngredientsShouldFail() {
        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        String accessToken = createResponse.path("accessToken");

        // Явно передаем null
        Map<String, Object> orderData = new HashMap<>();
        orderData.put("ingredients", null);

        Response orderResponse = given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderData)
                .post(Config.CREATING_AN_ORDER);

        orderResponse.then()
                .statusCode(400)
                .body("success", equalTo(false));

        System.out.println("Заказ с null значением ingredients отклонен");
    }

    @Test
    @DisplayName("Создание заказа с некорректным хешем ингредиента")
    public void createOrderWithInvalidIngredientHashShouldFail() {

        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        accessToken = createResponse.path("accessToken");

        //Формируем заказ с несуществующим хешем
        String invalidHash = "invalid_hash_12345";
        Map<String, Object> orderData = Map.of(
                "ingredients", Arrays.asList(invalidHash, invalidHash, invalidHash)
        );

        //Отправляем запрос
        Response orderResponse = given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(orderData)
                .post(Config.CREATING_AN_ORDER);

        //Должна быть ошибка
        orderResponse.then()
                .statusCode(500);

        System.out.println("Заказ с некорректным хешем - ошибка сервера");
    }
}
