package general;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class User {

    private final String email;
    private final String password;
    private final String name;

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
