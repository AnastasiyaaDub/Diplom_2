import general.Config;
import general.User;
import general.UserGeneral;
import io.qameta.allure.junit4.DisplayName;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.junit.After;
import org.junit.BeforeClass;
import org.junit.Test;

import static org.hamcrest.Matchers.notNullValue;
import static org.hamcrest.core.IsEqual.equalTo;

public class UserRegistrationTest {

    private String accessToken;

    @BeforeClass
    public static void setUp() {
        RestAssured.baseURI = Config.BASE_URL;
        RestAssured.filters(new AllureRestAssured());
    }


    @After
    public void tearDown() {
        if (accessToken != null) {
            UserGeneral.deleteUser(accessToken);
        }
    }


    @Test
    @DisplayName("Создание уникального пользователя")
    public void createUniqueUserSuccess() {

        User uniqueUser = User.generateRandom();
        Response response = UserGeneral.createUser(uniqueUser);

        response.then()
                .body("success", equalTo(true))
                .body("user.email", equalTo(uniqueUser.getEmail()))
                .body("user.name", equalTo(uniqueUser.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        accessToken = response.path("accessToken");
        System.out.println("Создан пользователь: " + uniqueUser.getEmail());
    }

    @Test
    @DisplayName("Создание пользователя без email")
    public void createUserWithoutEmail() {
        User invalidUser = new User("", "password123", "Test User");

        UserGeneral.createUser(invalidUser)
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", Matchers.equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    public void createUserWithoutPassword() {
        User invalidUser = new User("test@example.com", "", "Test User");

        UserGeneral.createUser(invalidUser)
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", Matchers.equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    public void createUserWithoutName() {
        User invalidUser = new User("test@example.com", "password123", "");

        UserGeneral.createUser(invalidUser)
                .then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", Matchers.equalTo("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    public void createExistingUserFails() {
        // 1. Создаём пользователя
        User existingUser = User.generateRandom();
        Response firstResponse = UserGeneral.createUser(existingUser);
        firstResponse.then().statusCode(200);

        // 2. Пытаемся создать такого же
        Response secondResponse = UserGeneral.createUser(existingUser);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", Matchers.equalTo("User already exists"));
    }
}

