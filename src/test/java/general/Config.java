package general;


public class Config {

    //общая ссылка
    public static final String BASE_URL = "https://stellarburgers.education-services.ru/api";

    //регистрация пользователя POST
    public static final String CREATING_A_USER = "/auth/register";

    //логин пользователя POST
    public static final String AUTHORIZATION = "/auth/login";

    //изменение данных пользователя PATCH
    public static final String MODIFY_USER = "/auth/user";

    //удаление пользователя DELETE
    public static final String DELETE_USER = "/auth/user";

    //получить ингредиенты GET
    public static final String INGREDIENTS = "/ingredients";

    //создание заказа POST
    public static final String CREATING_AN_ORDER = "/orders";

    //получение заказов конкретного пользователя GET
    public static final String USER_ORDERS = "/orders";

    //обновление токена ???


}
