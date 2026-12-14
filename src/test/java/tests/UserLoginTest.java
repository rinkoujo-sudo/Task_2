package tests;

import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import utils.UserGenerator;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class UserLoginTest {

    private final UserClient userClient = new UserClient();
    private User user;
    private String accessToken;

    @BeforeEach
    @Description("Создаём пользователя перед тестом логина")
    public void setUp() {
        user = UserGenerator.getRandomUser();
        Response response = userClient.createUser(user);
        accessToken = response.jsonPath().getString("accessToken");
    }

    @AfterEach
    @Description("Удаляем созданного пользователя после теста")
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    public void testLoginExistingUser() {
        Response response = userClient.login(user);
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.email", equalTo(user.getEmail()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    public void testLoginWithWrongPassword() {
        user.setPassword("wrong_password_123");
        Response response = userClient.login(user);
        response.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}