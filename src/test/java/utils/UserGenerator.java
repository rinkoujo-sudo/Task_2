package utils;

import models.User;
import java.util.Random;

public class UserGenerator {

    // Метод, который создаёт уникального пользователя
    public static User getRandomUser() {
        // Генерируем случайное число, чтобы email всегда был разным
        int randomInt = new Random().nextInt(1000000);
        String email = "test_user_" + randomInt + "@yandex.ru";
        String password = "password123";
        String name = "User_" + randomInt;

        return new User(email, password, name);
    }
}