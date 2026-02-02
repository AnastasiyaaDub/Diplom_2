package general;

import io.qameta.allure.Step;
import io.restassured.response.Response;


import static io.restassured.RestAssured.given;

public class UserGeneral {

    @Step("Регистрация нового пользователя")
    public static Response createUser(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(Config.CREATING_A_USER);
    }

    @Step("Логин пользователя")
    public static Response login(User user) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(Config.AUTHORIZATION);
    }


    @Step("Изменение данных пользователя")
    public static Response updateUser(String accessToken, User updatedData) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(updatedData)
                .when()
                .patch(Config.MODIFY_USER);
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .delete(Config.DELETE_USER);
    }

    @Step("Получение данных пользователя")
    public static Response getUserData(String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .when()
                .get(Config.MODIFY_USER);
    }
}
