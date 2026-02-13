package general;

import com.github.javafaker.Faker;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Locale;

@Getter
@AllArgsConstructor
public class User {

    private final String email;
    private final String password;
    private final String name;

    private static final Faker faker = new Faker(new Locale("ru"));
    // метод для создания случайного пользователя
    public static User generateRandom() {
        String email = faker.internet().emailAddress();
        String password = faker.internet().password(6, 10); // Пароль от 6 до 10 символов
        String name = faker.name().firstName();

        return new User(email, password, name);
    }
}
