import org.example.User;
import io.qameta.allure.Description;
import io.qameta.allure.junit4.DisplayName;
import io.restassured.response.Response;
import org.junit.After;
import org.junit.Test;

import java.util.Map;

import static org.hamcrest.Matchers.*;

/**
 * Тесты для ручки создания заказа POST /api/orders
 */
public class CreateOrderTests extends BaseTest {

    private String accessToken;
    private User createdUser;

    @After
    public void tearDown() {
        if (accessToken != null && !accessToken.isEmpty()) {
            deleteUser(accessToken);
        }
    }

    @Test
    @DisplayName("Создание заказа с авторизацией")
    @Description("Проверка успешного создания заказа авторизованным пользователем")
    public void createOrderWithAuthorizationTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        Map<String, Object> orderBody = createOrderBody(VALID_INGREDIENT_1, VALID_INGREDIENT_2);
        Response response = createOrder(orderBody, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа с валидными ингредиентами")
    @Description("Проверка создания заказа с корректными ID ингредиентов")
    public void createOrderWithValidIngredientsTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        Map<String, Object> orderBody = createOrderBody(VALID_INGREDIENT_1, VALID_INGREDIENT_2);
        Response response = createOrder(orderBody, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Проверка создания заказа неавторизованным пользователем")
    public void createOrderWithoutAuthorizationTest() {
        Map<String, Object> orderBody = createOrderBody(VALID_INGREDIENT_1, VALID_INGREDIENT_2);
        Response response = createOrder(orderBody, null);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов")
    @Description("Проверка ошибки при создании заказа без ингредиентов")
    public void createOrderWithoutIngredientsTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        Map<String, Object> orderBody = createOrderBody();
        Response response = createOrder(orderBody, accessToken);

        response.then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("message", equalTo("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с неверным хешем ингредиента")
    @Description("Проверка ошибки при передаче невалидного хеша ингредиента")
    public void createOrderWithInvalidIngredientHashTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        Map<String, Object> orderBody = createOrderBody(INVALID_INGREDIENT);
        Response response = createOrder(orderBody, accessToken);

        response.then()
                .statusCode(500);
    }

    @Test
    @DisplayName("Создание заказа с одним ингредиентом")
    @Description("Проверка создания заказа с одним ингредиентом")
    public void createOrderWithOneIngredientTest() {
        createdUser = generateUniqueUser();
        Response registerResponse = registerUser(createdUser);
        accessToken = registerResponse.path("accessToken");

        Map<String, Object> orderBody = createOrderBody(VALID_INGREDIENT_1);
        Response response = createOrder(orderBody, accessToken);

        response.then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("name", notNullValue())
                .body("order.number", notNullValue());
    }
}