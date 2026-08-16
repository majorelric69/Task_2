import org.example.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import static org.hamcrest.Matchers.equalTo;

/**
 * Тесты для ручки обновления данных пользователя PATCH /api/auth/user
 */
public class UpdateUserTests extends BaseTest {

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
    @DisplayName("Изменение данных пользователя с авторизацией")
    @Description("Проверка успешного обновления данных авторизованным пользователем")
    public void updateUserWithAuthorizationTest() {
        User updatedUser = generateUniqueUser();
        Response response = updateUser(updatedUser, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("user.email", equalTo(updatedUser.getEmail()))
                .body("user.name", equalTo(updatedUser.getName()));
    }

    @Test
    @DisplayName("Изменение данных пользователя без авторизации")
    @Description("Проверка ошибки при попытке обновить данные без токена")
    public void updateUserWithoutAuthorizationTest() {
        User updatedUser = generateUniqueUser();
        Response response = updateUser(updatedUser, null);

        response.then()
                .statusCode(401)
                .body("success", equalTo(false))
                .body("message", equalTo("You should be authorised"));
    }

    @Test
    @DisplayName("Изменение email на уже существующий")
    @Description("Проверка ошибки при использовании занятого email")
    public void updateUserWithExistingEmailTest() {
        User secondUser = generateUniqueUser();
        Response secondResponse = registerUser(secondUser);
        String secondUserToken = secondResponse.path("accessToken");

        try {
            createdUser.setEmail(secondUser.getEmail());
            Response response = updateUser(createdUser, accessToken);

            response.then()
                    .statusCode(403)
                    .body("success", equalTo(false))
                    .body("message", equalTo("User with such email already exists"));
        } finally {
            if (secondUserToken != null && !secondUserToken.isEmpty()) {
                deleteUser(secondUserToken);
            }
        }
    }
}