package general;

public class User {

    private final String email;
    private final String password;
    private final String name;

    // Конструктор
    public User(String email, String password, String name) {
        this.email = email;
        this.password = password;
        this.name = name;
    }

    // Геттеры
    public String getEmail() {

        return email;
    }
    public String getPassword() {

        return password;
    }
    public String getName() {

        return name;
    }

    // метод для создания случайного пользователя
    public static User generateRandom() {
        long timestamp = System.currentTimeMillis();
        return new User(
                "testuser_" + timestamp + "@example.com",
                "pass_" + timestamp,
                "User_" + timestamp
        );
    }

}
