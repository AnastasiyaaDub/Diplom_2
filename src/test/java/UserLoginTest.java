import general.Config;
import general.User;
import general.UserGeneral;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.hamcrest.Matchers.*;

public class UserLoginTest {

    @BeforeClass
    public static void setupClass() {
        RestAssured.baseURI = Config.BASE_URL;
        RestAssured.filters(new AllureRestAssured());
    }

    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null) {
            UserGeneral.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void loginWithValidCredentialsSuccess() {
        //Создаём пользователя
        User user = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(user);
        registerResponse.then().statusCode(200);

        // Сохраняем токен для удаления
        accessToken = registerResponse.path("accessToken");

        //Логинимся под ним
        Response loginResponse = UserGeneral.login(user);

        //Проверяем успешный логин
        loginResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user", notNullValue())
                .body("user.email", not(emptyString()))
                .body("user.name", not(emptyString()));
    }

    @Test
    @DisplayName("Логин с неверным email")
    public void loginWithWrongEmailFails() {
        //Создаём пользователя
        User realUser = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(realUser);
        registerResponse.then().statusCode(200);

        accessToken = registerResponse.path("accessToken");

        //Пытаемся залогиниться с неверным email
        User wrongEmailUser = new User(
                "wrong_" + realUser.getEmail(),
                realUser.getPassword(),
                ""
        );

        Response loginResponse = UserGeneral.login(wrongEmailUser);

        //Проверяем ошибку
        loginResponse.then()
                .statusCode(401) // Unauthorized
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void loginWithWrongPasswordFails() {
        // Создаём пользователя
        User realUser = User.generateRandom();
        Response registerResponse = UserGeneral.createUser(realUser);
        registerResponse.then().statusCode(200);

        accessToken = registerResponse.path("accessToken");

        //Пытаемся залогиниться с неверным паролем
        User wrongPasswordUser = new User(
                realUser.getEmail(),
                "wrong_" + realUser.getPassword(),
                ""
        );

        Response loginResponse = UserGeneral.login(wrongPasswordUser);

        //Проверяем ошибку
        loginResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}
