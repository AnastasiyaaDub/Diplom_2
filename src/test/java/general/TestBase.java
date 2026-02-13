package general;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;
import org.junit.After;
import org.junit.BeforeClass;

public abstract class TestBase {

    protected static RequestSpecification requestSpec;
    protected String accessToken;

    @BeforeClass
    public static void setupClass() {

        System.out.println(">>> SETUP CLASS STARTED <<<");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        RestAssured.baseURI = Config.BASE_URL;
        requestSpec = new RequestSpecBuilder()
                .setBaseUri(Config.BASE_URL)
                .addFilter(new AllureRestAssured())
                .build();


        // Проверка, что спецификация создана
        System.out.println(">>> RequestSpec created. Base URI inside: " + requestSpec.toString());
    }

    @After
    public void tearDown() {
        if (accessToken != null) {
            UserGeneral.deleteUser(accessToken, requestSpec);
            System.out.println("Пользователь удален");
        }
    }

}
