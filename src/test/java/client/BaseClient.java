package client;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.specification.RequestSpecification;

public class BaseClient {
    // Выносим базовый URL в константу
    protected static final String BASE_URL = "https://stellarburgers.education-services.ru";

    // Создаём базовую спецификацию (настройки) для всех запросов
    protected RequestSpecification getBaseSpec() {
        return new RequestSpecBuilder()
                .setBaseUri(BASE_URL)
                .addHeader("Content-Type", "application/json") // Говорим серверу, что шлём JSON
                .build();
    }
}