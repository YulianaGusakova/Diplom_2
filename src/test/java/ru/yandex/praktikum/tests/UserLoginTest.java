package ru.yandex.praktikum.tests;

import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.ValidatableResponse;
import net.datafaker.Faker;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import ru.yandex.praktikum.constants.UserTestData;
import ru.yandex.praktikum.pojo.User;
import ru.yandex.praktikum.steps.UserSteps;
import static java.net.HttpURLConnection.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

public class UserLoginTest extends BaseTest {
    private final UserSteps userSteps = new UserSteps();
    private User user;

    @Before
    public void setUpLogin() {
        Faker faker = new Faker();
        user = new User();
        user.withEmail(faker.internet().emailAddress())
                .withPassword(faker.internet().password())
                .withName(faker.name().firstName());
        userSteps.createUser(user);
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("Проверяет, что при логине существующего пользователя, авторизация завершается успешно: HTTP/1.1 200 OK, получаем accessToken, refreshToken, email и имя пользователя")
   public void userLoginTest() {
        userSteps
                .loginUser(user)
                .statusCode(HTTP_OK)
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", notNullValue())
                .body("user.name", notNullValue());
    }
    @Test
    @DisplayName("Вход с неверным email и паролем")
    @Description("Проверяет, что при попытке авторизации пользователя с неверным email и паролем, получаем ошибку: HTTP/1.1 401 Unauthorized, success: false, message: email or password are incorrect")
public void userLoginWithIncorrectEmailAndPassword() {
        user.withEmail(UserTestData.INCORRECT_EMAIL);
        user.withPassword(UserTestData.INCORRECT_PASSWORD);
        userSteps
                .loginUser(user)
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Вход с неверным email")
    @Description("Проверяет, что при попытке авторизации пользователя с неверным email, получаем ошибку: HTTP/1.1 401 Unauthorized, success: false, message: email or password are incorrect")
    public void userLoginWithIncorrectEmail() {
        user.withEmail(UserTestData.INCORRECT_EMAIL);
        userSteps
                .loginUser(user)
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Вход с неверным паролем")
    @Description("Проверяет, что при попытке авторизации пользователя с неверным паролем, получаем ошибку: HTTP/1.1 401 Unauthorized, success: false, message: email or password are incorrect")
    public void userLoginWithIncorrectPassword() {
        user.withPassword(UserTestData.INCORRECT_PASSWORD);
        userSteps
                .loginUser(user)
                .statusCode(HTTP_UNAUTHORIZED)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }
    @After
    public void tearDownLogin() {
        try {
            if (user != null && user.getAccessToken() != null) {
                try {
                    userSteps.deleteUser(user);
                } catch (Exception e) {
                    System.out.println("Не удалось удалить пользователя с accessToken: " + user.getAccessToken());
                }
            } else {
                try {
                    ValidatableResponse response = userSteps.loginUser(user);
                    String accessToken = response.extract().body().path("accessToken");
                    if (accessToken != null) {
                        user.withAccessToken(accessToken);
                        userSteps.deleteUser(user);
                    }
                } catch (Exception e) {
                    System.out.println("Не удалось получить accessToken пользователя для удаления");
                }
            }
        } catch (Exception e) {
            System.out.println("Ошибка при очистке данных: " + e.getMessage());
        }
    }
}
