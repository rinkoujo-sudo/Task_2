package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import utils.UserGenerator;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class UserCreationTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private String accessToken;

    @AfterEach
    @Description("Удаление созданного пользователя после теста")
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверяем, что можно создать нового уникального пользователя")
    public void testCreateUniqueUser() {
        user = UserGenerator.getRandomUser();

        Response response = userClient.createUser(user);

        // Проверяем код ответа 200 и что success = true
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(user.getEmail()))
                .body("user.name", equalTo(user.getName()));

        // Сохраняем токен для удаления в tearDown
        accessToken = response.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверяем, что нельзя создать двух пользователей с одинаковым email")
    public void testCreateAlreadyRegisteredUser() {
        user = UserGenerator.getRandomUser();

        // Сначала создаём пользователя
        Response firstResponse = userClient.createUser(user);
        accessToken = firstResponse.jsonPath().getString("accessToken");

        // Пытаемся создать его ещё раз
        Response secondResponse = userClient.createUser(user);

        // Проверяем код ответа 403 и сообщение об ошибке
        secondResponse.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля")
    @Description("Проверяем, что нельзя создать пользователя без пароля")
    public void testCreateUserWithoutPassword() {
        user = UserGenerator.getRandomUser();
        user.setPassword(null); // Убираем пароль

        Response response = userClient.createUser(user);

        // Проверяем код ответа 403 и сообщение об ошибке
        response.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}