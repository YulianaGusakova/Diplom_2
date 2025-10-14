package ru.yandex.praktikum.steps;

import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.constants.ApiEndPoints;
import ru.yandex.praktikum.pojo.Order;

import static io.restassured.RestAssured.given;

public class OrderSteps {
    @Step("Создание заказа")
    public ValidatableResponse createOrder(Order order, String accessToken) {
        return given()
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(ApiEndPoints.ORDER_CREATE_POST)
                .then();
    }
}
