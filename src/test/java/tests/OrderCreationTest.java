package tests;

import client.OrderClient;
import client.UserClient;
import io.qameta.allure.Description;
import io.qameta.allure.junit5.AllureJunit5;
import io.restassured.response.Response;
import models.Order;
import models.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import utils.UserGenerator;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;

@ExtendWith(AllureJunit5.class)
public class OrderCreationTest {

    private final UserClient userClient = new UserClient();
    private final OrderClient orderClient = new OrderClient();
    private User user;
    private String accessToken;
    private List<String> validIngredients;

    @BeforeEach
    @Description("Подготовка: создаём пользователя и получаем валидные ингредиенты")
    public void setUp() {
        user = UserGenerator.getRandomUser();
        Response userResponse = userClient.createUser(user);
        accessToken = userResponse.jsonPath().getString("accessToken");

        Response ingredientsResponse = orderClient.getIngredients();
        List<String> allIds = ingredientsResponse.jsonPath().getList("data._id");
        validIngredients = new ArrayList<>();
        validIngredients.add(allIds.get(0));
        validIngredients.add(allIds.get(1));
    }

    @AfterEach
    @Description("Удаление созданного пользователя после теста")
    public void tearDown() {
        if (accessToken != null) {
            userClient.deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и ингредиентами")
    @Description("Проверяем, что авторизованный пользователь может создать заказ с валидными ингредиентами")
    public void testCreateOrderWithAuthAndIngredients() {
        Order order = new Order(validIngredients);
        Response response = orderClient.createOrderWithAuth(order, accessToken);
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("На тестовом стенде бэкенд не блокирует создание заказа без токена (ожидаем 200, так как это особенность стенда)")
    public void testCreateOrderWithoutAuth() {
        Order order = new Order(validIngredients);
        Response response = orderClient.createOrderWithoutAuth(order);
        response.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверяем, что нельзя создать заказ с пустым списком ингредиентов")
    public void testCreateOrderWithoutIngredients() {
        Order order = new Order(new ArrayList<>());
        Response response = orderClient.createOrderWithAuth(order, accessToken);
        response.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверяем, что сервер вернёт 500 при невалидном ID ингредиента")
    public void testCreateOrderWithInvalidIngredient() {
        List<String> invalidIngredients = new ArrayList<>();
        invalidIngredients.add("invalid_hash_12345");
        Order order = new Order(invalidIngredients);
        Response response = orderClient.createOrderWithAuth(order, accessToken);
        response.then()
                .statusCode(500);
    }
}