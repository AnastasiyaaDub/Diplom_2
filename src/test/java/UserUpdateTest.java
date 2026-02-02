import general.Config;
import general.User;
import general.UserGeneral;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import static io.restassured.RestAssured.given;
import static org.hamcrest.core.IsEqual.equalTo;

public class UserUpdateTest {

    @BeforeClass
    public static void setupClass() {
        RestAssured.baseURI = Config.BASE_URL;
    }

    private String accessToken;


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
    @DisplayName("Изменение email с авторизацией")
    public void updateEmailWithAuthorizationSuccess() {
        User uniqueUser = User.generateRandom();
        Response createResponse = UserGeneral.createUser(uniqueUser);

        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = createResponse.path("accessToken");
        System.out.println("Создан пользователь: " + uniqueUser.getEmail());

        // Новые данные
        User updatedData = new User(
                "updated_" + System.currentTimeMillis() + "@example.com",
                uniqueUser.getPassword(),
                uniqueUser.getName()
        );

        // Изменяем данные
        Response updateResponse = UserGeneral.updateUser(accessToken, updatedData);

        // Проверяем успех
        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedData.getEmail()))
                .body("user.name", equalTo(updatedData.getName()));
        System.out.println("Данные успешно изменены: " + updatedData.getEmail());

        // Проверяем, что можно залогиниться с новым email
        UserGeneral.login(updatedData)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
        System.out.println("Логин " + updatedData.getEmail());
    }


}
