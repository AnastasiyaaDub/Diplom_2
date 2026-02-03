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
import static io.restassured.RestAssured.given;

import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.core.IsEqual.equalTo;

public class UserUpdateTest {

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
                .body("user", Matchers.notNullValue())
                .body("user.email", not(emptyString()))
                .body("user.name", not(emptyString()));
        System.out.println("Данные успешно изменены: " + updatedData.getEmail());

        // Проверяем, что можно залогиниться с новым email
        UserGeneral.login(updatedData)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));
        System.out.println("Логин " + updatedData.getEmail());
    }

    @Test
    @DisplayName("Изменение пароля с авторизацией")
    public void updatePasswordWithAuthorizationSuccess() {

        User uniqueUser = User.generateRandom();
        Response createResponse = UserGeneral.createUser(uniqueUser);

        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = createResponse.path("accessToken");
        System.out.println("Создан пользователь: " + uniqueUser.getEmail());

        // Новый пароль
        String newPassword = "newpassword_" + System.currentTimeMillis();
        User updatedData = new User(
                uniqueUser.getEmail(),
                newPassword,
                uniqueUser.getName()
        );

        // Изменяем пароль
        Response updateResponse = UserGeneral.updateUser(accessToken, updatedData);

        // Проверяем успех
        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user", Matchers.notNullValue())
                .body("user.email", not(emptyString()))
                .body("user.name", not(emptyString()));

        System.out.println("Пароль изменён для: " + uniqueUser.getEmail());

        // Проверяем, что новый пароль работает
        UserGeneral.login(updatedData)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        System.out.println("Логин с новым паролем успешен");
    }

    @Test
    @DisplayName("Изменение имени с авторизацией")
    public void updateNameWithAuthorizationSuccess() {

        User uniqueUser = User.generateRandom();
        Response createResponse = UserGeneral.createUser(uniqueUser);

        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = createResponse.path("accessToken");
        System.out.println("Создан пользователь: " + uniqueUser.getEmail());

        //Новое имя
        String newName = "UpdatedName_" + System.currentTimeMillis();
        User updatedData = new User(
                uniqueUser.getEmail(),
                uniqueUser.getPassword(),
                newName
        );

        // Изменяем имя
        Response updateResponse = UserGeneral.updateUser(accessToken, updatedData);

        // Проверяем успех
        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user", Matchers.notNullValue())
                .body("user.email", not(emptyString()))
                .body("user.name", not(emptyString()));

        System.out.println("Имя изменено на: " + newName);

        // Проверяем, что можно залогиниться
        UserGeneral.login(uniqueUser)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        System.out.println("Логин успешен после изменения имени");
    }

    @Test
    @DisplayName("Изменение всех данных пользователя")
    public void updateAllFieldsWithAuthorizationSuccess() {

        User uniqueUser = User.generateRandom();
        Response createResponse = UserGeneral.createUser(uniqueUser);

        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = createResponse.path("accessToken");
        System.out.println("Создан пользователь: " + uniqueUser.getEmail());

        //Все новые данные
        User updatedData = new User(
                "allnew_" + System.currentTimeMillis() + "@example.com",
                "newpassword_" + System.currentTimeMillis(),
                "NewName_" + System.currentTimeMillis()
        );

        // Изменяем всё
        Response updateResponse = UserGeneral.updateUser(accessToken, updatedData);

        // Проверяем успех
        updateResponse.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user", Matchers.notNullValue())
                .body("user.email", equalTo(updatedData.getEmail()))
                .body("user.name", equalTo(updatedData.getName()));

        System.out.println("Все данные изменены: " + updatedData);

        // Проверяем логин с новыми данными
        UserGeneral.login(updatedData)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        System.out.println("Логин с новыми данными успешен");
    }

    @Test
    @DisplayName("Изменение данных без авторизации")
    public void updateUserWithoutAuthorizationFails() {

        User uniqueUser = User.generateRandom();
        Response createResponse = UserGeneral.createUser(uniqueUser);

        createResponse.then()
                .statusCode(200)
                .body("success", equalTo(true));

        accessToken = createResponse.path("accessToken");
        System.out.println("Создан пользователь для теста: " + uniqueUser.getEmail());

        // Пытаемся изменить данные БЕЗ токена авторизации
        User updatedData = new User(
                "hacker@" + System.currentTimeMillis() + ".com",
                "hackedpassword",
                "Hacker"
        );

        Response updateResponse = given()
                .header("Content-type", "application/json")
                .body(updatedData)
                .when()
                .patch(Config.MODIFY_USER);

        // Проверяем, что без авторизации нельзя
        updateResponse.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo ("You should be authorised"));

        System.out.println("Без авторизации изменение отклонено (код 401)");

        //Проверяем, что данные НЕ изменились (логин со старыми данными работает)
        UserGeneral.login(uniqueUser)
                .then()
                .statusCode(200)
                .body("success", equalTo(true));

        System.out.println("Логин со старыми данными работает - данные не изменились");
    }

}
