package org.example;

import io.qameta.allure.Step;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import io.qameta.allure.restassured.AllureRestAssured;


import java.io.File;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

public class UserApiTest {

    private static final String USER_ENDPOINT = "/user";

    private User user;
    private boolean userCreated;

    @BeforeEach
    public void setUp() {
        RestAssured.baseURI = "https://petstore.swagger.io/v2";
        user = User.random();
        userCreated = false;
    }

    @AfterEach
    public void tearDown() {
        if (userCreated) {
            sendDeleteUserRequest(user.getUsername())
                    .then()
                    .statusCode(200);
        }
    }

    @Test
    @DisplayName("Positive case: Создание пользователя со всеми опциональными полями")
    public void userCanBeCreated() {
        Response response = sendCreateUserRequest(user);
        checkUserCreated(response);

        userCreated = true;
    }

    @Test
    @DisplayName("Negative case:Ошибка 500 на отправку поля id с типом string")
    public void cannotCreateUserWithWrongFieldType() {
        File json = new File("src/test/resources/userWrongType.json");
        Response response = sendCreateUserRequest(json);
        checkServerErrorOnWrongFieldType(response);
    }

    @Test
    @DisplayName("Positive case: Получить созданного пользователя по имени")
    public void existingUserCanBeFound() {
        sendCreateUserRequest(user);
        userCreated = true;

        Response response = sendGetUserRequest(user.getUsername());
        checkUserReturned(response);
    }

    @Test
    @DisplayName("Negative case: Поиск несуществующего пользователя")
    public void missingUserIsNotFound() {
        Response response = sendGetUserRequest("ghost" + System.nanoTime());
        checkUserNotFound(response);
    }

    @Step("Отправить POST-запрос на создание пользователя")
    public Response sendCreateUserRequest(Object body) {
        return given()
                .filter(new AllureRestAssured())
                .header("Content-type", "application/json")
                .body(body)
                .when()
                .post(USER_ENDPOINT);
    }

    @Step("Отправить GET-запрос на получение пользователя по имени")
    public Response sendGetUserRequest(String username) {
        return given()
                .filter(new AllureRestAssured())
                .pathParam("username", username)
                .when()
                .get(USER_ENDPOINT + "/{username}");
    }

    @Step("Отправить DELETE-запрос на удаление пользователя")
    public Response sendDeleteUserRequest(String username) {
        return given()
                .filter(new AllureRestAssured())
                .pathParam("username", username)
                .when()
                .delete(USER_ENDPOINT + "/{username}");
    }

    @Step("Проверить, что пользователь создан: код 200, message содержит переданный id")
    public void checkUserCreated(Response response) {
        response.then()
                .assertThat()
                .statusCode(200)
                .body("code", equalTo(200))
                .body("type", equalTo("unknown"))
                .body("message", equalTo(String.valueOf(user.getId())));
    }

    @Step("Проверка серверной ошибки на отправку невалидного id")
    public void checkServerErrorOnWrongFieldType(Response response) {
        response.then()
                .assertThat()
                .statusCode(500)
                .body("code", equalTo(500))
                .body("type", equalTo("unknown"))
                .body("message", equalTo("something bad happened"));
    }

    @Step("Проверить, что вернулись данные созданного пользователя")
    public void checkUserReturned(Response response) {
        response.then()
                .assertThat()
                .statusCode(200)
                .body("username", equalTo(user.getUsername()))
                .body("email", equalTo(user.getEmail()));
    }

    @Step("Проверить ответ, что пользователь не найден")
    public void checkUserNotFound(Response response) {
        response.then()
                .assertThat()
                .statusCode(404)
                .body("code", equalTo(1))
                .body("type", equalTo("error"))
                .body("message", equalTo("User not found"));
    }
}
