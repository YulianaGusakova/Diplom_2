package ru.yandex.praktikum.steps;
import io.qameta.allure.Step;
import io.restassured.response.ValidatableResponse;
import ru.yandex.praktikum.constants.ApiEndPoints;
import ru.yandex.praktikum.pojo.User;

import static io.restassured.RestAssured.given;
import static java.net.HttpURLConnection.*;

public class UserSteps {
    @Step("Создание пользователя")
    public ValidatableResponse createUser(User user) {
        return given()
                .body(user)
                .when()
                .post(ApiEndPoints.USER_CREATE_POST)
                .then();
    }

    @Step("Логин пользователя")
    public ValidatableResponse loginUser(User user) {
        return given()
                .body(user)
                .when()
                .post(ApiEndPoints.USER_LOGIN_POST)
                .then();
    }

    @Step("Удаление пользователя")
    public ValidatableResponse deleteUser(User user) {
               return given()
                .headers("Authorization", user.getAccessToken())
                .when()
        .delete(ApiEndPoints.USER_DELETE_DEL)
                .then();
    }
}
