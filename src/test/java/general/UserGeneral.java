package general;

import io.qameta.allure.Step;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;


import static io.restassured.RestAssured.given;

public class UserGeneral {

    @Step("Регистрация нового пользователя")
    public static Response createUser(User user, RequestSpecification requestSpec) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(Config.CREATING_A_USER);
    }

    @Step("Логин пользователя")
    public static Response login(User user, RequestSpecification requestSpec) {
        return given()
                .header("Content-type", "application/json")
                .body(user)
                .when()
                .post(Config.AUTHORIZATION);
    }


    @Step("Изменение данных пользователя")
    public static Response updateUser(String accessToken, User updatedData, RequestSpecification requestSpec) {
        return given()
                .header("Content-type", "application/json")
                .header("Authorization", accessToken)
                .body(updatedData)
                .when()
                .patch(Config.MODIFY_USER);
    }

    @Step("Удаление пользователя")
    public static Response deleteUser(String accessToken, RequestSpecification spec) {

        return given(spec)
                .header("Authorization", accessToken)
                .when()
                .delete(Config.DELETE_USER);
    }
}
