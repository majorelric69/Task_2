import org.example.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Тесты для ручки авторизации пользователя POST /api/auth/login
 */
public class LoginUserTests extends BaseTest {

    private User createdUser;
    private String accessToken;

    @Before
    public void createUserBeforeTest() {
        createdUser = generateUniqueUser();
        Response response = registerUser(createdUser);
        accessToken = response.path("accessToken");
    }

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Логин под существующим пользователем")
    @Description("Проверка успешной авторизации зарегистрированного пользователя")
    public void loginExistingUserTest() {
        Response response = loginUser(createdUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue())
                .body("user.email", equalTo(createdUser.getEmail()))
                .body("user.name", equalTo(createdUser.getName()));
    }

    @Test
    @DisplayName("Логин с неверным логином и паролем")
    @Description("Проверка ошибки при авторизации с неправильным email и паролем")
    public void loginWithInvalidCredentialsTest() {
        User invalidUser = new User(
                "wrong@test.com",
                "wrongpassword",
                null
        );

        Response response = loginUser(invalidUser);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("email or password are incorrect"));
    }
}