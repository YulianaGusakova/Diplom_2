package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.pojo.Order;
import ru.yandex.praktikum.pojo.User;
import ru.yandex.praktikum.steps.OrderSteps;
import ru.yandex.praktikum.steps.UserSteps;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.CoreMatchers.notNullValue;

import java.util.Collections;
import java.util.List;

public class OrderCreateTest extends BaseTest {
    private final UserSteps userSteps = new UserSteps();
    private User user;
    private Order order;
    private final OrderSteps orderSteps = new OrderSteps();
    private String accessToken;
    private final List<String> validIngredients = List.of("61c0c5a71d1f82001bdaaa6d", "61c0c5a71d1f82001bdaaa70", "61c0c5a71d1f82001bdaaa75");
    private final List<String> wrongHashIngredients = List.of("111111111111111111111111", "222222222222222222222222");

    @Before
    public void setUpOrder() {
        Faker faker = new Faker();
        user = new User();
        order = new Order();
        user.withEmail(faker.internet().emailAddress())
                .withPassword(faker.internet().password())
                .withName(faker.name().firstName());
        accessToken = userSteps.createUser(user).extract().path("accessToken");
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и валидными ингредиентами")
    @Description("Проверяет, что при создании заказа авторизованным пользователем и при передаче валидных ингредиентов, заказ успешно создается: HTTP/1.1 200 ОК, success: true и получаем номер заказа")
    public void orderWithAuthAndIngredientsCreateTest() {
        order.withIngredients(validIngredients);
        orderSteps
                .createOrder(order, accessToken)
                .statusCode(HTTP_OK)
                .body("success", is(true))
                .body("order.number", notNullValue());
            }

    @Test
    @DisplayName("Создание заказа без авторизации и с валидными ингредиентами")
    @Description("Проверяет, что при создании заказа неавторизованным пользователем и при передаче валидных ингредиентов, получаем ошибку: HTTP/1.1 401 Unauthorized")
    public void orderWithoutAuthorizationCreateTest() {
        order.withIngredients(validIngredients);
        orderSteps
                .createOrder(order, "")
                .statusCode(HTTP_UNAUTHORIZED);
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и без ингредиентов")
    @Description("Проверяет, что при создании заказа авторизованным пользователем и без указания ингредиентов, получаем ошибку: HTTP/1.1 400 Bad Request, success: false, message: Ingredient ids must be provided")
    public void orderWithoutIngredientsCreateTest() {
        order.withIngredients(Collections.emptyList());
        orderSteps
                .createOrder(order, accessToken)
                .statusCode(HTTP_BAD_REQUEST)
                .body("success", is(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с авторизацией и неверным хешем ингредиентов")
    @Description("Проверяет, что при создании заказа авторизованным пользователем и при передаче неверного хеша ингредиентов, получаем ошибку: HTTP/1.1 500 Internal Server Error")
    public void orderWithWrongHashIngredientsCreateTest() {
        order.withIngredients(wrongHashIngredients);
        orderSteps
                .createOrder(order, accessToken)
                .statusCode(HTTP_INTERNAL_ERROR);
    }

    @After
    public void tearDownOrder() {
        try {
            if (user.getAccessToken() != null) {
                String accessToken = userSteps
                        .createUser(user)
                        .extract().body().path("accessToken");
                user.withAccessToken(accessToken);
                userSteps.deleteUser(user);
            }
        } catch (Exception e) {
            System.out.println("Ошибка при очистке данных" + e.getMessage());
        }
    }
    }
