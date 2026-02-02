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

import static org.hamcrest.Matchers.*;

public class UserLoginTest {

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
    @DisplayName("Логин под существующим пользователем")
    public void loginWithValidCredentialsSuccess() {
        // 1. Создаём пользователя
        User user = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(user);
        registerResponse.then().statusCode(200);

        // Сохраняем токен для удаления
        accessToken = registerResponse.path("accessToken");

        // 2. Логинимся под ним
        Response loginResponse = UserGeneral.login(user);

        // 3. Проверяем успешный логин
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void loginWithWrongEmailFails() {
        // 1. Создаём пользователя
        User realUser = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(realUser);
        registerResponse.then().statusCode(200);

        accessToken = registerResponse.path("accessToken");

        // 2. Пытаемся залогиниться с неверным email
        User wrongEmailUser = new User(
                "wrong_" + realUser.getEmail(),
                realUser.getPassword(),
                ""
        );

        Response loginResponse = UserGeneral.login(wrongEmailUser);

        // 3. Проверяем ошибку
        loginResponse.then()
                .statusCode(401) // Unauthorized
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void loginWithWrongPasswordFails() {
        // 1. Создаём пользователя
        User realUser = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(realUser);
        registerResponse.then().statusCode(200);

        accessToken = registerResponse.path("accessToken");

        // 2. Пытаемся залогиниться с неверным паролем
        User wrongPasswordUser = new User(
                realUser.getEmail(),
                "wrong_" + realUser.getPassword(),
                ""
        );

        Response loginResponse = UserGeneral.login(wrongPasswordUser);

        // 3. Проверяем ошибку
        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
