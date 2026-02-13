package general;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.specification.RequestSpecification;
import org.junit.After;
import org.junit.BeforeClass;

public abstract class TestBase {

    protected static RequestSpecification requestSpec;
    protected String accessToken;

    @BeforeClass
    public static void setupClass() {
        // Создаем спецификацию один раз для класса
        requestSpec = RestAssured.given()
                .baseUri(Config.BASE_URL)
                .filter(new AllureRestAssured());
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            UserGeneral.deleteUser(accessToken, requestSpec);
        }
    }

}
