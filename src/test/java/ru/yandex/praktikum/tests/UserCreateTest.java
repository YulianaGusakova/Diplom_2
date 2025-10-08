package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.pojo.User;
import ru.yandex.praktikum.steps.UserSteps;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class UserCreateTest extends BaseTest {
    private UserSteps userSteps = new UserSteps();
    private User user;

    @Before
    public void setUp() {
        Faker faker = new Faker();
        user = new User();
        user.withEmail(faker.internet().emailAddress())
                .withPassword(faker.internet().password())
                .withName(faker.name().firstName());
    }
    @Test
    @DisplayName("Успешное создание уникального пользователя")
    @Description("Проверяет, что при передаче всех обязательных параметров будет успешно создана учетная запись пользователя: HTTP/1.1 200 Ok, body: success: true")
    public void uniqueUserCreateTest() {
        userSteps
                .createUser(user)
                .statusCode(HTTP_OK)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Проверяет, что при повторном создании пользователя, который уже зарегистрирован, получаем ошибку: HTTP/1.1 403 Forbidden, success: false, message: User already exists")
    public void userDoubleCreateTest() {
        userSteps
                .createUser(user);
        userSteps
                .createUser(user)
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без email")
    @Description("Проверяет, что при попытке создать пользователя без email, получаем ошибку: HTTP/1.1  403 Forbidden, success: false, message: Email, password and name are required fields")
public void userWithoutEmailCreateTest() {
        user.withEmail("");
        userSteps
                .createUser(user)
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без пароля")
    @Description("Проверяет, что при попытке создать пользователя без пароля, получаем ошибку: HTTP/1.1  403 Forbidden, success: false, message: Email, password and name are required fields")
    public void userWithoutPasswordCreateTest() {
        user.withPassword("");
        userSteps
                .createUser(user)
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без имени")
    @Description("Проверяет, что при попытке создать пользователя без имени, получаем ошибку: HTTP/1.1  403 Forbidden, success: false, message: Email, password and name are required fields")
    public void userWithoutNameCreateTest() {
        user.withName("");
        userSteps
                .createUser(user)
                .statusCode(HTTP_FORBIDDEN)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @After
    public void tearDown() {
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
