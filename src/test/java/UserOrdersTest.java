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
import java.util.Arrays;
import java.util.List;
import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;


public class UserOrdersTest {

    private String accessToken;

    @BeforeClass
    public static void setUp() {
        RestAssured.baseURI = Config.BASE_URL;
    }


    @After
    public void tearDown() {
        if (accessToken != null) {
            given()
                    .header("Authorization", accessToken)
                    .when()
                    .delete(Config.DELETE_USER)
                    .then()
                    .statusCode(202);
        }
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    public void getOrdersForAuthorizedUser() {

        User user = User.generateRandom();
        Response createResponse = UserGeneral.createUser(user);
        createResponse.then().statusCode(200);
        String accessToken = createResponse.path("accessToken");


        // Получаем ингредиенты
        Response ingredientsResponse = OrderGeneral.getIngredients();
        ingredientsResponse.then().statusCode(200);
        List<String> ingredientIds = ingredientsResponse.jsonPath().getList("data._id");

        // Создаем заказ
        String bunId = ingredientIds.get(0);
        String fillingId = ingredientIds.size() > 2 ? ingredientIds.get(2) : bunId;
        List<String> orderIngredients = Arrays.asList(bunId, fillingId, bunId);

        Response orderResponse = OrderGeneral.createOrder(accessToken, orderIngredients);


        //Получаем список заказов
        Response ordersResponse = OrderGeneral.getUserOrders(accessToken);

        //Проверяем структуру ответа
        ordersResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("orders.size()", greaterThanOrEqualTo(1))
                .body("orders[0].ingredients.size()", greaterThanOrEqualTo(1))
                .body("orders[0]._id", org.hamcrest.Matchers.not(""))
                .body("orders[0].status", org.hamcrest.Matchers.not(""))
                .body("orders[0].number", notNullValue())
                .body("orders[0].createdAt", org.hamcrest.Matchers.not(""))
                .body("orders[0].updatedAt", org.hamcrest.Matchers.not(""))
                .body("total", greaterThanOrEqualTo(1))
                .body("totalToday", greaterThanOrEqualTo(1));

        System.out.println("Список заказов получен успешно: " + ordersResponse.asPrettyString());
    }

    @Test
    @DisplayName("Получение заказов без авторизации пользователя")
    public void getOrdersWithoutAuthShouldFail() {
        // Пытаемся получить заказы БЕЗ токена
        Response ordersResponse = given()
                .get(Config.USER_ORDERS);

        // Проверяем, что возвращается ошибка 401
        ordersResponse.then()
                .statusCode(401)
                .body("success", equalTo(false));

        System.out.println("Получение заказов без авторизации отклонено с кодом 401");
        System.out.println("Ответ: " + ordersResponse.asPrettyString());
    }
}
