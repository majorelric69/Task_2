import org.example.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.notNullValue;

/**
 * Тесты для ручки создания пользователя POST /api/auth/register
 */
public class CreateUserTests extends BaseTest {

    private User createdUser;
    private String accessToken;

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание уникального пользователя")
    @Description("Проверка успешной регистрации нового пользователя")
    public void createUniqueUserTest() {
        createdUser = generateUniqueUser();
        Response response = registerUser(createdUser);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(createdUser.getEmail()))
                .body("user.name", equalTo(createdUser.getName()))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());

        accessToken = response.path("accessToken");
    }

    @Test
    @DisplayName("Создание уже зарегистрированного пользователя")
    @Description("Проверка ошибки при попытке создать пользователя с существующим email")
    public void createExistingUserTest() {
        createdUser = generateUniqueUser();
        Response firstResponse = registerUser(createdUser);
        accessToken = firstResponse.path("accessToken");

        Response secondResponse = registerUser(createdUser);

        secondResponse.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля")
    @Description("Проверка ошибки при регистрации без одного из полей")
    public void createUserWithoutRequiredFieldTest() {
        User userWithoutEmail = new User(null, "password123", "TestUser");
        Response response = registerUser(userWithoutEmail);

        response.then()
                .statusCode(403)
                .body("success", equalTo(false))
                .body("message", equalTo("Email, password and name are required fields"));
    }
}